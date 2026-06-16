package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.entity.*;
import com.hrms.hrms_backend.dto.request.SalaryStructureComponentRequestDTO;
import com.hrms.hrms_backend.exception.DuplicateResourceException;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.PayrollMapper;
import com.hrms.hrms_backend.repository.*;
import com.hrms.hrms_backend.service.interfaces.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.hrms.hrms_backend.dto.request.AuditLogRequestDTO;

import java.time.LocalDate;
import java.util.Map;
import com.hrms.hrms_backend.dto.response.PayrollItemResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import com.hrms.hrms_backend.entity.PayrollItem;

@Service
@RequiredArgsConstructor
public class PayrollServiceImplementation implements PayrollServiceInterface {

    private final SalaryComponentRepository salaryComponentRepository;
    private final EmployeeSalaryStructureRepository employeeSalaryStructureRepository;
    private final PayCycleRepository payCycleRepository;
    private final PayrollRepository payrollRepository;
    private final PayslipRepository payslipRepository;
    private final GlPostingRepository glPostingRepository;
    private final EmployeeRepository employeeRepository;
    private final AuditLogServiceInterface auditLogServiceInterface;
    private final PayrollItemRepository payrollItemRepository;
    private final EmailServiceInterface emailServiceInterface;
    private final CurrentUserServiceInterface currentUserServiceInterface;


    // NEW: Attendance + Leave + Salary calculation engine
    private final PayrollCalculationServiceInterface payrollCalculationService;

    @Override
    public List<SalaryComponentResponseDTO> createSalaryComponents(
            List<SalaryComponentRequestDTO> requestDTOs
    ) {
        UUID currentUserId =
                currentUserServiceInterface.getCurrentUserId();

        List<SalaryComponent> components = requestDTOs.stream()
                .map(requestDTO -> {

                    boolean exists = salaryComponentRepository
                            .existsByBranchIdAndComponentNameIgnoreCaseAndDeletedAtIsNull(
                                    requestDTO.getBranchId(),
                                    requestDTO.getComponentName()
                            );

                    if (exists) {
                        throw new DuplicateResourceException(
                                "Salary component already exists in this branch: "
                                        + requestDTO.getComponentName()
                        );
                    }

                    SalaryComponent component =
                            PayrollMapper.toSalaryComponentEntity(requestDTO);

                    component.setCreatedBy(currentUserId);

                    return component;
                })
                .toList();

        return salaryComponentRepository.saveAll(components)
                .stream()
                .map(PayrollMapper::toSalaryComponentResponse)
                .toList();
    }

    @Override
    public List<SalaryComponentResponseDTO> getSalaryComponents(
            UUID organizationId,
            UUID branchId
    ) {

        return salaryComponentRepository
                .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .map(PayrollMapper::toSalaryComponentResponse)
                .toList();
    }

    @Override
    public List<EmployeeSalaryStructureResponseDTO> assignSalaryStructures(
            List<EmployeeSalaryStructureRequestDTO> requestDTOs
    ) {

        return requestDTOs.stream()
                .map(this::assignSingleSalaryStructure)
                .toList();
    }

    @Override
    public EmployeeSalaryStructureResponseDTO reviseSalaryStructure(
            SalaryStructureRevisionRequestDTO requestDTO
    ) {

        Employee employee = getActiveEmployee(
                requestDTO.getEmployeeId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId()
        );

        SalaryComponent component = salaryComponentRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        requestDTO.getComponentId(),
                        requestDTO.getOrganizationId(),
                        requestDTO.getBranchId()
                )
                .orElseThrow(() -> new ResourceNotFoundException("Salary component not found"));

        if (requestDTO.getNewAmount() == null ||
                requestDTO.getNewAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("New salary amount must be greater than zero");
        }

        if (requestDTO.getEffectiveFrom() == null) {
            throw new InvalidRequestException("Effective from date is required");
        }

        boolean componentAlreadyAssigned = employeeSalaryStructureRepository
                .existsByEmployeeIdAndComponentIdAndDeletedAtIsNull(
                        requestDTO.getEmployeeId(),
                        requestDTO.getComponentId()
                );

        if (!componentAlreadyAssigned) {
            throw new ResourceNotFoundException(
                    "Salary component is not assigned to this employee. Assign salary structure first."
            );
        }

        boolean sameEffectiveDateExists = employeeSalaryStructureRepository
                .existsByEmployeeIdAndComponentIdAndEffectiveFromAndDeletedAtIsNull(
                        requestDTO.getEmployeeId(),
                        requestDTO.getComponentId(),
                        requestDTO.getEffectiveFrom()
                );

        if (sameEffectiveDateExists) {
            throw new DuplicateResourceException(
                    "Salary structure already exists for this employee, component, and effective date"
            );
        }

        EmployeeSalaryStructure activeStructure = employeeSalaryStructureRepository
                .findFirstByEmployeeIdAndComponentIdAndEffectiveToIsNullAndDeletedAtIsNullOrderByEffectiveFromDesc(
                        employee.getReferenceId(),
                        component.getReferenceId()
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active salary structure not found for this employee and component"
                ));

        if (!requestDTO.getEffectiveFrom().isAfter(activeStructure.getEffectiveFrom())) {
            throw new InvalidRequestException(
                    "New effective date must be after current active salary effective date"
            );
        }

        activeStructure.setEffectiveTo(requestDTO.getEffectiveFrom().minusDays(1));
        activeStructure.setModifiedAt(LocalDateTime.now());
        activeStructure.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        employeeSalaryStructureRepository.save(activeStructure);

        EmployeeSalaryStructure newStructure = EmployeeSalaryStructure.builder()
                .organizationId(requestDTO.getOrganizationId())
                .branchId(requestDTO.getBranchId())
                .employeeId(employee.getReferenceId())
                .componentId(component.getReferenceId())
                .amount(requestDTO.getNewAmount())
                .effectiveFrom(requestDTO.getEffectiveFrom())
                .effectiveTo(null)
                .createdAt(LocalDateTime.now())
                .createdBy(
                        currentUserServiceInterface.getCurrentUserId()
                )
                .build();

        EmployeeSalaryStructure savedStructure =
                employeeSalaryStructureRepository.save(newStructure);

        return PayrollMapper.toEmployeeSalaryStructureResponse(
                savedStructure,
                employee,
                component
        );
    }

    @Override
    public List<EmployeeSalaryStructureResponseDTO> getEmployeeSalaryStructure(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        Employee employee = getActiveEmployee(employeeId, organizationId, branchId);

        return employeeSalaryStructureRepository
                .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(structure -> {
                    SalaryComponent component = salaryComponentRepository
                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    structure.getComponentId(),
                                    organizationId,
                                    branchId
                            )
                            .orElse(null);

                    return PayrollMapper.toEmployeeSalaryStructureResponse(
                            structure,
                            employee,
                            component
                    );
                })
                .toList();
    }

    @Override
    public List<PayCycleResponseDTO> createPayCycles(
            List<PayCycleRequestDTO> requestDTOs
    ) {

        UUID currentUserId =
                currentUserServiceInterface.getCurrentUserId();

        List<PayCycle> payCycles = requestDTOs.stream()
                .map(requestDTO -> {

                    boolean exists = payCycleRepository
                            .existsByBranchIdAndCycleNameIgnoreCaseAndDeletedAtIsNull(
                                    requestDTO.getBranchId(),
                                    requestDTO.getCycleName()
                            );

                    if (exists) {
                        throw new DuplicateResourceException(
                                "Pay cycle already exists in this branch: "
                                        + requestDTO.getCycleName()
                        );
                    }

                    PayCycle payCycle =
                            PayrollMapper.toPayCycleEntity(requestDTO);

                    payCycle.setCreatedBy(currentUserId);

                    return payCycle;
                })
                .toList();

        return payCycleRepository.saveAll(payCycles)
                .stream()
                .map(PayrollMapper::toPayCycleResponse)
                .toList();
    }

    @Override
    public List<PayCycleResponseDTO> getPayCycles(
            UUID organizationId,
            UUID branchId
    ) {

        return payCycleRepository
                .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .map(PayrollMapper::toPayCycleResponse)
                .toList();
    }

    @Override
    public PayrollResponseDTO processPayroll(
            PayrollProcessRequestDTO requestDTO
    ) {

        UUID currentUserId =
                currentUserServiceInterface.getCurrentUserId();

        Employee employee = getActiveEmployee(
                requestDTO.getEmployeeId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId()
        );

        PayCycle payCycle = payCycleRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        requestDTO.getPayCycleId(),
                        requestDTO.getOrganizationId(),
                        requestDTO.getBranchId()
                )
                .orElseThrow(() -> new ResourceNotFoundException("Pay cycle not found"));

        if (requestDTO.getPayPeriodStart().isAfter(requestDTO.getPayPeriodEnd())) {
            throw new InvalidRequestException("Pay period start date cannot be after end date");
        }
        validatePayCyclePeriod(
                payCycle,
                requestDTO
        );

        if (requestDTO.getPayPeriodEnd()
                .isAfter(LocalDate.now())) {

            throw new InvalidRequestException(
                    "Payroll period is not yet completed"
            );
        }

        boolean payrollAlreadyExists = payrollRepository
                .existsByEmployeeIdAndPayCycleIdAndPayPeriodStartAndPayPeriodEndAndDeletedAtIsNull(
                        requestDTO.getEmployeeId(),
                        requestDTO.getPayCycleId(),
                        requestDTO.getPayPeriodStart(),
                        requestDTO.getPayPeriodEnd()
                );

        if (payrollAlreadyExists) {
            throw new DuplicateResourceException(
                    "Payroll already processed for this employee and pay period"
            );
        }

        // NEW: Payroll calculation engine
        PayrollCalculationResponseDTO calculation =
                payrollCalculationService.calculatePayroll(requestDTO);

        if (calculation.getPayableDays().compareTo(BigDecimal.ZERO) <= 0) {

            throw new InvalidRequestException(
                    "No payable days found for payroll period"
            );
        }

        if (calculation.getNetSalary().compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidRequestException("Net salary cannot be negative");
        }

        Payroll payroll = Payroll.builder()
                .organizationId(requestDTO.getOrganizationId())
                .branchId(requestDTO.getBranchId())
                .employeeId(employee.getReferenceId())
                .payCycleId(payCycle.getReferenceId())
                .payPeriodStart(requestDTO.getPayPeriodStart())
                .payPeriodEnd(requestDTO.getPayPeriodEnd())

                .grossSalary(calculation.getGrossSalary())
                .totalDeductions(calculation.getTotalDeductions())
                .netSalary(calculation.getNetSalary())

                .presentDays(calculation.getPresentDays())
                .absentDays(calculation.getAbsentDays())
                .paidLeaveDays(calculation.getPaidLeaveDays())
                .unpaidLeaveDays(calculation.getUnpaidLeaveDays())
                .payableDays(calculation.getPayableDays())
                .lopDays(calculation.getLopDays())
                .lopDeduction(calculation.getLopDeduction())
                .overtimeHours(calculation.getOvertimeHours())
                .overtimeAmount(calculation.getOvertimeAmount())

                .isOffCycle(requestDTO.getIsOffCycle())
                .offCycleReason(requestDTO.getOffCycleReason())
                .processedAt(LocalDateTime.now())
                .status(Payroll.PayrollStatus.PROCESSING)
                .createdAt(LocalDateTime.now())
                .createdBy(currentUserId)
                .build();

        Payroll savedPayroll = payrollRepository.save(payroll);
        savePayrollItems(
                savedPayroll,
                calculation.getPayrollItems(),
                currentUserId
        );

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(savedPayroll.getOrganizationId())
                        .branchId(savedPayroll.getBranchId())
                        .performerId(
                                currentUserId
                        )
                        .actionType("PROCESS")
                        .tableName("payroll")
                        .recordId(savedPayroll.getReferenceId())
                        .oldValues(Map.of())
                        .newValues(Map.of(
                                "employeeId", savedPayroll.getEmployeeId().toString(),
                                "payPeriodStart", savedPayroll.getPayPeriodStart().toString(),
                                "payPeriodEnd", savedPayroll.getPayPeriodEnd().toString(),
                                "grossSalary", savedPayroll.getGrossSalary(),
                                "netSalary", savedPayroll.getNetSalary(),
                                "status", savedPayroll.getStatus().name()
                        ))
                        .build()
        );

//        generatePayslip(
//                savedPayroll,
//                currentUserId
//        );
        generateGlPostings(
                savedPayroll,
                currentUserId
        );

        savedPayroll.setStatus(Payroll.PayrollStatus.PROCESSED);

        savedPayroll.setModifiedAt(LocalDateTime.now());

        payrollRepository.save(savedPayroll);

        String employeeName =
                employee.getFirstName()
                        + (employee.getLastName() != null
                        ? " " + employee.getLastName()
                        : "");

        emailServiceInterface.sendPayrollProcessedEmail(
                employee.getEmail(),
                employeeName,
                savedPayroll.getNetSalary().toString(),
                savedPayroll.getPayPeriodStart()
                        + " to "
                        + savedPayroll.getPayPeriodEnd()
        );

        List<PayrollItem> payrollItems =
                payrollItemRepository
                        .findByPayrollIdAndDeletedAtIsNull(
                                savedPayroll.getReferenceId()
                        );

        return PayrollMapper.toPayrollResponse(
                savedPayroll,
                employee,
                payCycle,
                payrollItems
        );
    }


    @Override
    public PayrollResponseDTO markPayrollAsPaid(
            UUID payrollId,
            UUID organizationId,
            UUID branchId,
            PayrollPaymentRequestDTO requestDTO
    ) {


        UUID currentUserId =
                currentUserServiceInterface.getCurrentUserId();
        Payroll payroll = payrollRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        payrollId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payroll not found"
                        )
                );

        if (payroll.getStatus() == Payroll.PayrollStatus.PAID) {

            throw new InvalidRequestException(
                    "Payroll is already paid"
            );
        }

        if (payroll.getStatus() != Payroll.PayrollStatus.LOCKED) {

            throw new InvalidRequestException(
                    "Only locked payroll can be marked as paid"
            );
        }

        if (requestDTO.getBankReferenceNo() == null
                || requestDTO.getBankReferenceNo().isBlank()) {

            throw new InvalidRequestException(
                    "Bank reference number is required"
            );
        }

        payroll.setStatus(
                Payroll.PayrollStatus.PAID
        );

        payroll.setBankReferenceNo(
                requestDTO.getBankReferenceNo()
        );

        payroll.setModifiedAt(
                LocalDateTime.now()
        );

        payroll.setModifiedBy(
                currentUserId
        );

        Payroll updatedPayroll =
                payrollRepository.save(payroll);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(
                                updatedPayroll.getOrganizationId()
                        )
                        .branchId(
                                updatedPayroll.getBranchId()
                        )
                        .performerId(
                                currentUserId
                        )
                        .actionType("MARK_PAID")
                        .tableName("payroll")
                        .recordId(
                                updatedPayroll.getReferenceId()
                        )
                        .oldValues(
                                Map.of(
                                        "status",
                                        "LOCKED"
                                )
                        )
                        .newValues(
                                Map.of(
                                        "status",
                                        updatedPayroll.getStatus().name(),
                                        "bankReferenceNo",
                                        updatedPayroll.getBankReferenceNo() != null
                                                ? updatedPayroll.getBankReferenceNo()
                                                : ""
                                )
                        )
                        .build()
        );

        Employee employee = getActiveEmployee(
                updatedPayroll.getEmployeeId(),
                organizationId,
                branchId
        );

        String employeeName =
                employee.getFirstName()
                        + (
                        employee.getLastName() != null
                                ? " " + employee.getLastName()
                                : ""
                );

        emailServiceInterface.sendPayrollPaidEmail(
                employee.getEmail(),
                employeeName,
                updatedPayroll.getNetSalary().toString(),
                updatedPayroll.getBankReferenceNo()
        );

        PayCycle payCycle =
                updatedPayroll.getPayCycleId() == null
                        ? null
                        : payCycleRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                updatedPayroll.getPayCycleId(),
                                organizationId,
                                branchId
                        )
                        .orElse(null);

        List<PayrollItem> payrollItems =
                payrollItemRepository
                        .findByPayrollIdAndDeletedAtIsNull(
                                updatedPayroll.getReferenceId()
                        );

        return PayrollMapper.toPayrollResponse(
                updatedPayroll,
                employee,
                payCycle,
                payrollItems
        );
    }

    @Override
    public PayrollResponseDTO lockPayroll(
            UUID payrollId,
            UUID organizationId,
            UUID branchId,
            PayrollLockRequestDTO requestDTO
    ) {

        Payroll payroll = payrollRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        payrollId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payroll not found")
                );

        if (payroll.getStatus() != Payroll.PayrollStatus.PROCESSED) {

            throw new InvalidRequestException(
                    "Only processed payroll can be locked"
            );
        }

        payroll.setStatus(Payroll.PayrollStatus.LOCKED);

        payroll.setModifiedAt(LocalDateTime.now());

        payroll.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        Payroll updatedPayroll = payrollRepository.save(payroll);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(updatedPayroll.getOrganizationId())
                        .branchId(updatedPayroll.getBranchId())
                        .performerId(
                                currentUserServiceInterface.getCurrentUserId()
                        )
                        .actionType("LOCK")
                        .tableName("payroll")
                        .recordId(updatedPayroll.getReferenceId())
                        .oldValues(Map.of(
                                "status", "PROCESSED"
                        ))
                        .newValues(Map.of(
                                "status", "LOCKED"
                        ))
                        .build()
        );

        Employee employee = getActiveEmployee(
                updatedPayroll.getEmployeeId(),
                organizationId,
                branchId
        );

        PayCycle payCycle = updatedPayroll.getPayCycleId() == null
                ? null
                : payCycleRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        updatedPayroll.getPayCycleId(),
                        organizationId,
                        branchId
                )
                .orElse(null);

        List<PayrollItem> payrollItems =
                payrollItemRepository
                        .findByPayrollIdAndDeletedAtIsNull(
                                updatedPayroll.getReferenceId()
                        );

        return PayrollMapper.toPayrollResponse(
                updatedPayroll,
                employee,
                payCycle,
                payrollItems
        );
    }


    @Override
    public PayrollResponseDTO cancelPayroll(
            UUID payrollId,
            UUID organizationId,
            UUID branchId,
            PayrollCancelRequestDTO requestDTO
    ) {

        Payroll payroll = payrollRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        payrollId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payroll not found")
                );

        if (payroll.getStatus() == Payroll.PayrollStatus.PAID) {

            throw new InvalidRequestException(
                    "Paid payroll cannot be cancelled"
            );
        }

        if (payroll.getStatus() == Payroll.PayrollStatus.LOCKED) {

            throw new InvalidRequestException(
                    "Locked payroll cannot be cancelled"
            );
        }

        if (payroll.getStatus() == Payroll.PayrollStatus.CANCELLED) {

            throw new InvalidRequestException(
                    "Payroll already cancelled"
            );
        }

        if (requestDTO.getCancelReason() == null
                || requestDTO.getCancelReason().isBlank()) {

            throw new InvalidRequestException(
                    "Cancellation reason is required"
            );
        }

        payroll.setStatus(Payroll.PayrollStatus.CANCELLED);

        payroll.setCancelReason(requestDTO.getCancelReason());

        payroll.setModifiedAt(LocalDateTime.now());

        payroll.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        Payroll updatedPayroll = payrollRepository.save(payroll);

        Employee employee = getActiveEmployee(
                updatedPayroll.getEmployeeId(),
                organizationId,
                branchId
        );

        String employeeName =
                employee.getFirstName()
                        + (
                        employee.getLastName() != null
                                ? " " + employee.getLastName()
                                : ""
                );

        // ===== ADD THIS BLOCK =====

        emailServiceInterface.sendPayrollCancelledEmail(
                employee.getEmail(),
                employeeName,
                requestDTO.getCancelReason()
        );

        // ==========================

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(updatedPayroll.getOrganizationId())
                        .branchId(updatedPayroll.getBranchId())
                        .performerId(
                                currentUserServiceInterface.getCurrentUserId()
                        )
                        .actionType("CANCEL")
                        .tableName("payroll")
                        .recordId(updatedPayroll.getReferenceId())
                        .oldValues(Map.of(
                                "status", "PROCESSED"
                        ))
                        .newValues(Map.of(
                                "status", "CANCELLED",
                                "cancelReason",
                                requestDTO.getCancelReason()
                        ))
                        .build()
        );

        PayCycle payCycle = updatedPayroll.getPayCycleId() == null
                ? null
                : payCycleRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        updatedPayroll.getPayCycleId(),
                        organizationId,
                        branchId
                )
                .orElse(null);

        List<PayrollItem> payrollItems =
                payrollItemRepository
                        .findByPayrollIdAndDeletedAtIsNull(
                                updatedPayroll.getReferenceId()
                        );

        return PayrollMapper.toPayrollResponse(
                updatedPayroll,
                employee,
                payCycle,
                payrollItems
        );
    }

    @Override
    public List<PayrollResponseDTO> getPayrollsByEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        Employee employee = getActiveEmployee(employeeId, organizationId, branchId);

        return payrollRepository
                .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(payroll -> {
                    PayCycle payCycle = payroll.getPayCycleId() == null
                            ? null
                            : payCycleRepository
                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    payroll.getPayCycleId(),
                                    organizationId,
                                    branchId
                            )
                            .orElse(null);

                    List<PayrollItem> payrollItems =
                            payrollItemRepository
                                    .findByPayrollIdAndDeletedAtIsNull(
                                            payroll.getReferenceId()
                                    );

                    return PayrollMapper.toPayrollResponse(
                            payroll,
                            employee,
                            payCycle,
                            payrollItems
                    );
                })
                .toList();
    }

    @Override
    public PayslipResponseDTO getPayslipByPayroll(
            UUID payrollId,
            UUID organizationId,
            UUID branchId
    ) {

        Payroll payroll = payrollRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        payrollId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Payroll not found"));

        Payslip payslip = payslipRepository
                .findByPayrollIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        payroll.getReferenceId(),
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Payslip not found"));

        return PayrollMapper.toPayslipResponse(payslip);
    }

    @Override
    public List<GlPostingResponseDTO> getGlPostingsByPayroll(
            UUID payrollId,
            UUID organizationId,
            UUID branchId
    ) {

        Payroll payroll = payrollRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        payrollId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Payroll not found"));

        return glPostingRepository
                .findByPayrollIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        payroll.getReferenceId(),
                        organizationId,
                        branchId
                )
                .stream()
                .map(PayrollMapper::toGlPostingResponse)
                .toList();
    }

    private EmployeeSalaryStructureResponseDTO assignSingleSalaryStructure(
            EmployeeSalaryStructureRequestDTO requestDTO
    ) {

        Employee employee = getActiveEmployee(
                requestDTO.getEmployeeId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId()
        );

        if (requestDTO.getEffectiveFrom() == null) {
            throw new InvalidRequestException("Effective from date is required");
        }

        if (requestDTO.getComponents() == null ||
                requestDTO.getComponents().isEmpty()) {
            throw new InvalidRequestException("At least one salary component is required");
        }

        EmployeeSalaryStructure lastSavedStructure = null;
        SalaryComponent lastComponent = null;

        for (SalaryStructureComponentRequestDTO componentDTO : requestDTO.getComponents()) {

            SalaryComponent component = salaryComponentRepository
                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                            componentDTO.getComponentId(),
                            requestDTO.getOrganizationId(),
                            requestDTO.getBranchId()
                    )
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Salary component not found")
                    );

            if (componentDTO.getAmount() == null ||
                    componentDTO.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new InvalidRequestException(
                        "Salary amount must be greater than zero"
                );
            }

            boolean componentAlreadyAssigned = employeeSalaryStructureRepository
                    .existsByEmployeeIdAndComponentIdAndDeletedAtIsNull(
                            requestDTO.getEmployeeId(),
                            componentDTO.getComponentId()
                    );

            if (componentAlreadyAssigned) {
                throw new DuplicateResourceException(
                        "Salary component already assigned: "
                                + component.getComponentName()
                );
            }

            EmployeeSalaryStructure structure = EmployeeSalaryStructure.builder()
                    .organizationId(requestDTO.getOrganizationId())
                    .branchId(requestDTO.getBranchId())
                    .employeeId(requestDTO.getEmployeeId())
                    .componentId(componentDTO.getComponentId())
                    .amount(componentDTO.getAmount())
                    .effectiveFrom(requestDTO.getEffectiveFrom())
                    .effectiveTo(requestDTO.getEffectiveTo())
                    .createdAt(LocalDateTime.now())
                    .createdBy(
                            currentUserServiceInterface.getCurrentUserId()
                    )
                    .build();

            lastSavedStructure =
                    employeeSalaryStructureRepository.save(structure);

            lastComponent = component;
        }

        return PayrollMapper.toEmployeeSalaryStructureResponse(
                lastSavedStructure,
                employee,
                lastComponent
        );
    }

    private void generatePayslip(Payroll payroll, UUID createdBy) {

        String filePath = "/payslips/" +
                payroll.getEmployeeId() +
                "-" +
                payroll.getPayPeriodStart() +
                "-" +
                payroll.getPayPeriodEnd() +
                ".pdf";

        Payslip payslip = Payslip.builder()
                .organizationId(payroll.getOrganizationId())
                .branchId(payroll.getBranchId())
                .payrollId(payroll.getReferenceId())
                .filePath(filePath)
                .generatedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .createdBy(createdBy)
                .build();

        payslipRepository.save(payslip);
    }

    private void generateGlPostings(Payroll payroll, UUID createdBy) {

        GlPosting salaryExpensePosting = GlPosting.builder()
                .organizationId(payroll.getOrganizationId())
                .branchId(payroll.getBranchId())
                .payrollId(payroll.getReferenceId())
                .postingDate(payroll.getPayPeriodEnd())
                .accountCode("SALARY_EXPENSE")
                .debitAmount(payroll.getGrossSalary())
                .creditAmount(BigDecimal.ZERO)
                .remarks("Salary expense posted for payroll")
                .createdAt(LocalDateTime.now())
                .createdBy(createdBy)
                .build();

        GlPosting payablePosting = GlPosting.builder()
                .organizationId(payroll.getOrganizationId())
                .branchId(payroll.getBranchId())
                .payrollId(payroll.getReferenceId())
                .postingDate(payroll.getPayPeriodEnd())
                .accountCode("SALARY_PAYABLE")
                .debitAmount(BigDecimal.ZERO)
                .creditAmount(payroll.getNetSalary())
                .remarks("Net salary payable posted for payroll")
                .createdAt(LocalDateTime.now())
                .createdBy(createdBy)
                .build();

        GlPosting deductionPosting = GlPosting.builder()
                .organizationId(payroll.getOrganizationId())
                .branchId(payroll.getBranchId())
                .payrollId(payroll.getReferenceId())
                .postingDate(payroll.getPayPeriodEnd())
                .accountCode("DEDUCTION_PAYABLE")
                .debitAmount(BigDecimal.ZERO)
                .creditAmount(
                        payroll.getTotalDeductions()
                )
                .remarks("Payroll deductions payable")
                .createdAt(LocalDateTime.now())
                .createdBy(createdBy)
                .build();

        glPostingRepository.save(salaryExpensePosting);
        glPostingRepository.save(payablePosting);
        glPostingRepository.save(deductionPosting);
    }


    private void savePayrollItems(
            Payroll payroll,
            List<PayrollItemDataResponseDTO> payrollItems,
            UUID createdBy
    ) {

        List<PayrollItem> items = payrollItems.stream()
                .map(item ->
                        PayrollItem.builder()

                                .organizationId(payroll.getOrganizationId())
                                .branchId(payroll.getBranchId())

                                .payrollId(payroll.getReferenceId())

                                .componentName(item.getComponentName())

                                .itemType(item.getItemType())

                                .amount(item.getAmount())

                                .remarks(item.getRemarks())

                                .createdAt(LocalDateTime.now())
                                .createdBy(createdBy)

                                .build()
                )
                .toList();

        payrollItemRepository.saveAll(items);
    }

    private void validatePayrollNotLocked(
            Payroll payroll
    ) {

        if (payroll.getStatus() == Payroll.PayrollStatus.LOCKED) {

            throw new InvalidRequestException(
                    "Locked payroll cannot be modified"
            );
        }
    }
    private Employee getActiveEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        Employee employee = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found"
                        )
                );

        if (employee.getStatus()
                != Employee.EmployeeStatus.ACTIVE) {

            throw new InvalidRequestException(
                    "Payroll can only be processed for active employees"
            );
        }

        return employee;
    }
    private void validatePayCyclePeriod(
            PayCycle payCycle,
            PayrollProcessRequestDTO requestDTO
    ) {

        if (payCycle.getPayDay() < 1
                || payCycle.getPayDay() > 31) {

            throw new InvalidRequestException(
                    "Invalid pay day configured"
            );
        }

        if (requestDTO.getPayPeriodStart()
                .isAfter(requestDTO.getPayPeriodEnd())) {

            throw new InvalidRequestException(
                    "Invalid payroll period"
            );
        }

        if (!Boolean.TRUE.equals(requestDTO.getIsOffCycle())) {

            if (requestDTO.getPayPeriodStart().getDayOfMonth()
                    != payCycle.getStartDay()) {

                throw new InvalidRequestException(
                        "Payroll start date does not match pay cycle"
                );
            }

            if (requestDTO.getPayPeriodEnd().getDayOfMonth()
                    != payCycle.getEndDay()) {

                throw new InvalidRequestException(
                        "Payroll end date does not match pay cycle"
                );
            }
        }
    }
}
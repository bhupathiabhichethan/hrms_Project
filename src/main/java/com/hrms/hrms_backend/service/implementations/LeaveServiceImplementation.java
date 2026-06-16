package com.hrms.hrms_backend.service.implementations;


import com.hrms.hrms_backend.dto.request.AuditLogRequestDTO;
import com.hrms.hrms_backend.dto.response.LeaveAnalyticsResponseDTO;
import com.hrms.hrms_backend.entity.*;
import com.hrms.hrms_backend.repository.*;
import com.hrms.hrms_backend.service.interfaces.*;

import java.time.LocalDate;
import java.util.Map;
import com.hrms.hrms_backend.dto.request.LeaveRequestApplyDTO;
import com.hrms.hrms_backend.dto.request.LeaveReviewRequestDTO;
import com.hrms.hrms_backend.dto.request.LeaveTypeRequestDTO;
import com.hrms.hrms_backend.dto.response.LeaveRequestResponseDTO;
import com.hrms.hrms_backend.dto.response.LeaveTypeResponseDTO;
import com.hrms.hrms_backend.exception.DuplicateResourceException;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.LeaveMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.hrms.hrms_backend.dto.request.NotificationRequestDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import com.hrms.hrms_backend.repository.LeaveBalanceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaveServiceImplementation implements LeaveServiceInterface {

    private final LeaveTypeRepository leaveTypeRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final EmployeeRepository employeeRepository;
    private final NotificationServiceInterface notificationServiceInterface;
    private final AuditLogServiceInterface auditLogServiceInterface;
    private final EmailServiceInterface emailServiceInterface;
    private final CurrentUserServiceInterface currentUserServiceInterface;
    private final PayrollRepository payrollRepository;


    @Override
    public List<LeaveTypeResponseDTO> createLeaveTypes(List<LeaveTypeRequestDTO> requestDTOs) {

        List<LeaveType> leaveTypes = requestDTOs.stream()

                .map(requestDTO -> {
                    requestDTO.setCreatedBy(
                            currentUserServiceInterface.getCurrentUserId()
                    );
                    boolean leaveNameExists = leaveTypeRepository
                            .existsByBranchIdAndLeaveNameIgnoreCaseAndDeletedAtIsNull(
                                    requestDTO.getBranchId(),
                                    requestDTO.getLeaveName()
                            );

                    if (leaveNameExists) {
                        throw new DuplicateResourceException(
                                "Leave type already exists: " + requestDTO.getLeaveName()
                        );
                    }

                    boolean leaveCodeExists = leaveTypeRepository
                            .existsByBranchIdAndLeaveCodeIgnoreCaseAndDeletedAtIsNull(
                                    requestDTO.getBranchId(),
                                    requestDTO.getLeaveCode()
                            );

                    if (leaveCodeExists) {
                        throw new DuplicateResourceException(
                                "Leave code already exists: " + requestDTO.getLeaveCode()
                        );
                    }

                    return LeaveMapper.toLeaveTypeEntity(requestDTO);
                })
                .toList();

        return leaveTypeRepository.saveAll(leaveTypes)
                .stream()
                .map(LeaveMapper::toLeaveTypeResponse)
                .toList();
    }

    @Override
    public List<LeaveTypeResponseDTO> getLeaveTypes(UUID organizationId, UUID branchId) {

        return leaveTypeRepository
                .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(organizationId, branchId)
                .stream()
                .map(LeaveMapper::toLeaveTypeResponse)
                .toList();
    }

    @Override
    public List<LeaveRequestResponseDTO> applyLeaves(List<LeaveRequestApplyDTO> requestDTOs) {

        return requestDTOs.stream()
                .map(this::applySingleLeave)
                .toList();
    }
    @Override
    public LeaveRequestResponseDTO approveLeave(
            UUID leaveRequestId,
            LeaveReviewRequestDTO requestDTO,
            UUID organizationId,
            UUID branchId
    ) {

        LeaveRequest leaveRequest =
                getActiveLeaveRequest(
                        leaveRequestId,
                        organizationId,
                        branchId
                );

        if (leaveRequest.getStatus()
                != LeaveRequest.LeaveStatus.APPLIED) {

            throw new InvalidRequestException(
                    "Only applied leave request can be approved"
            );
        }

        Employee employee =
                getActiveEmployee(
                        leaveRequest.getEmployeeId(),
                        organizationId,
                        branchId
                );

        UUID reviewerEmployeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID reviewerUserId =
                currentUserServiceInterface.getCurrentUserId();

        AppUser.UserRole role =
                currentUserServiceInterface.getCurrentRole();

        boolean isManager =
                employee.getManagerId() != null
                        &&
                        employee.getManagerId().equals(
                                reviewerEmployeeId
                        );

        boolean isHR =
                role == AppUser.UserRole.HR;

        boolean isAdmin =
                role == AppUser.UserRole.ADMIN;

        if (!isManager && !isHR && !isAdmin) {

            throw new InvalidRequestException(
                    "Only Manager, HR or Admin can approve this leave request"
            );
        }

        getActiveEmployee(
                reviewerEmployeeId,
                organizationId,
                branchId
        );

        if (leaveRequest.getEmployeeId().equals(
                reviewerEmployeeId
        )) {

            throw new InvalidRequestException(
                    "Employee cannot review own leave request"
            );
        }

        LeaveType leaveType =
                leaveTypeRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                leaveRequest.getLeaveTypeId(),
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Leave type not found"
                                )
                        );


        List<Payroll> payrolls =
                payrollRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                leaveRequest.getEmployeeId(),
                                organizationId,
                                branchId
                        );

        boolean payrollLocked =
                payrolls.stream()
                        .anyMatch(payroll ->

                                leaveRequest.getStartDate()
                                        .compareTo(
                                                payroll.getPayPeriodEnd()
                                        ) <= 0

                                        &&

                                        leaveRequest.getEndDate()
                                                .compareTo(
                                                        payroll.getPayPeriodStart()
                                                ) >= 0

                                        &&

                                        (
                                                payroll.getStatus()
                                                        == Payroll.PayrollStatus.PROCESSED

                                                        ||

                                                        payroll.getStatus()
                                                                == Payroll.PayrollStatus.LOCKED

                                                        ||

                                                        payroll.getStatus()
                                                                == Payroll.PayrollStatus.PAID
                                        )
                        );

        if (payrollLocked) {

            throw new InvalidRequestException(
                    "Leave cannot be approved because payroll is already processed for selected dates"
            );
        }

        if (Boolean.TRUE.equals(
                leaveType.getPaidLeave()
        )) {

            deductPaidLeaveBalance(
                    leaveRequest,
                    reviewerUserId
            );
        }

        leaveRequest.setStatus(
                LeaveRequest.LeaveStatus.APPROVED
        );

        leaveRequest.setReviewedBy(
                reviewerEmployeeId
        );

        leaveRequest.setReviewerComments(
                requestDTO.getReviewerComments()
        );

        leaveRequest.setModifiedAt(
                LocalDateTime.now()
        );

        leaveRequest.setModifiedBy(
                reviewerUserId
        );

        LeaveRequest updatedLeaveRequest =
                leaveRequestRepository.save(
                        leaveRequest
                );


        emailServiceInterface.sendLeaveApprovedEmail(
                employee.getEmail(),
                leaveType.getLeaveName(),
                updatedLeaveRequest.getStartDate().toString(),
                updatedLeaveRequest.getEndDate().toString()
        );

        notificationServiceInterface.createNotification(
                NotificationRequestDTO.builder()
                        .organizationId(
                                updatedLeaveRequest.getOrganizationId()
                        )
                        .branchId(
                                updatedLeaveRequest.getBranchId()
                        )
                        .employeeId(
                                employee.getReferenceId()
                        )
                        .title("Leave Approved")
                        .message(
                                "Your leave request has been approved."
                        )
                        .createdBy(
                                reviewerUserId
                        )
                        .build()
        );

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(
                                updatedLeaveRequest.getOrganizationId()
                        )
                        .branchId(
                                updatedLeaveRequest.getBranchId()
                        )
                        .performerId(
                                reviewerUserId
                        )
                        .actionType("LEAVE_APPROVED")
                        .tableName("leave_request")
                        .recordId(
                                updatedLeaveRequest.getReferenceId()
                        )
                        .build()
        );

        return buildLeaveRequestResponse(
                updatedLeaveRequest
        );
    }
    @Override
    public LeaveRequestResponseDTO rejectLeave(
            UUID leaveRequestId,
            LeaveReviewRequestDTO requestDTO,
            UUID organizationId,
            UUID branchId
    ) {

        LeaveRequest leaveRequest =
                getActiveLeaveRequest(
                        leaveRequestId,
                        organizationId,
                        branchId
                );

        if (leaveRequest.getStatus()
                != LeaveRequest.LeaveStatus.APPLIED) {

            throw new InvalidRequestException(
                    "Only applied leave request can be rejected"
            );
        }

        Employee employee =
                getActiveEmployee(
                        leaveRequest.getEmployeeId(),
                        organizationId,
                        branchId
                );

        UUID reviewerEmployeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID reviewerUserId =
                currentUserServiceInterface.getCurrentUserId();

        AppUser.UserRole role =
                currentUserServiceInterface.getCurrentRole();

        boolean isManager =
                employee.getManagerId() != null
                        &&
                        employee.getManagerId().equals(
                                reviewerEmployeeId
                        );

        boolean isHR =
                role == AppUser.UserRole.HR;

        boolean isAdmin =
                role == AppUser.UserRole.ADMIN;

        if (!isManager && !isHR && !isAdmin) {

            throw new InvalidRequestException(
                    "Only Manager, HR or Admin can approve this leave request"
            );
        }

        leaveRequest.setStatus(
                LeaveRequest.LeaveStatus.REJECTED
        );

        leaveRequest.setReviewedBy(
                reviewerEmployeeId
        );

        leaveRequest.setReviewerComments(
                requestDTO.getReviewerComments()
        );

        leaveRequest.setModifiedAt(
                LocalDateTime.now()
        );

        leaveRequest.setModifiedBy(
                reviewerUserId
        );

        LeaveRequest updatedLeaveRequest =
                leaveRequestRepository.save(
                        leaveRequest
                );

        LeaveType leaveType =
                leaveTypeRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                leaveRequest.getLeaveTypeId(),
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Leave type not found"
                                )
                        );

        emailServiceInterface.sendLeaveRejectedEmail(
                employee.getEmail(),
                leaveType.getLeaveName(),
                updatedLeaveRequest.getStartDate().toString(),
                updatedLeaveRequest.getEndDate().toString(),
                requestDTO.getReviewerComments()
        );

        notificationServiceInterface.createNotification(
                NotificationRequestDTO.builder()
                        .organizationId(
                                updatedLeaveRequest.getOrganizationId()
                        )
                        .branchId(
                                updatedLeaveRequest.getBranchId()
                        )
                        .employeeId(
                                employee.getReferenceId()
                        )
                        .title("Leave Rejected")
                        .message(
                                "Your leave request has been rejected."
                        )
                        .createdBy(
                                reviewerUserId
                        )
                        .build()
        );

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(
                                updatedLeaveRequest.getOrganizationId()
                        )
                        .branchId(
                                updatedLeaveRequest.getBranchId()
                        )
                        .performerId(
                                reviewerUserId
                        )
                        .actionType("LEAVE_REJECTED")
                        .tableName("leave_request")
                        .recordId(
                                updatedLeaveRequest.getReferenceId()
                        )
                        .build()
        );

        return buildLeaveRequestResponse(
                updatedLeaveRequest
        );
    }

    @Override
    public List<LeaveRequestResponseDTO> getLeaveRequestsByEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        getActiveEmployee(employeeId, organizationId, branchId);

        return leaveRequestRepository
                .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildLeaveRequestResponse)
                .toList();
    }

    @Override
    public List<LeaveRequestResponseDTO> getAllAppliedLeaveRequests(
            UUID organizationId,
            UUID branchId
    ) {

        return leaveRequestRepository
                .findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                        organizationId,
                        branchId,
                        LeaveRequest.LeaveStatus.APPLIED
                )
                .stream()
                .map(this::buildLeaveRequestResponse)
                .toList();
    }
    private LeaveRequestResponseDTO applySingleLeave(
            LeaveRequestApplyDTO requestDTO
    ) {

        requestDTO.setCreatedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        Employee employee = getActiveEmployee(
                requestDTO.getEmployeeId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId()
        );


        System.out.println("===== LEAVE DEBUG =====");
        System.out.println("Leave Type Id = " + requestDTO.getLeaveTypeId());
        System.out.println("Organization Id = " + requestDTO.getOrganizationId());
        System.out.println("Branch Id = " + requestDTO.getBranchId());

        LeaveType leaveType = leaveTypeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        requestDTO.getLeaveTypeId(),
                        requestDTO.getOrganizationId(),
                        requestDTO.getBranchId()
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Leave type not found"
                        )
                );

        // ================= PAYROLL PERIOD CHECK =================

        List<Payroll> payrolls =
                payrollRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                requestDTO.getEmployeeId(),
                                requestDTO.getOrganizationId(),
                                requestDTO.getBranchId()
                        );

        boolean payrollLocked =
                payrolls.stream()
                        .anyMatch(payroll ->

                                requestDTO.getStartDate()
                                        .compareTo(
                                                payroll.getPayPeriodEnd()
                                        ) <= 0

                                        &&

                                        requestDTO.getEndDate()
                                                .compareTo(
                                                        payroll.getPayPeriodStart()
                                                ) >= 0

                                        &&

                                        (
                                                payroll.getStatus()
                                                        == Payroll.PayrollStatus.PROCESSED

                                                        ||

                                                        payroll.getStatus()
                                                                == Payroll.PayrollStatus.LOCKED

                                                        ||

                                                        payroll.getStatus()
                                                                == Payroll.PayrollStatus.PAID
                                        )
                        );

        if (payrollLocked) {

            throw new InvalidRequestException(
                    "Leave cannot be applied because payroll is already processed for selected dates"
            );
        }

        // ================= DATE VALIDATION =================

        if (requestDTO.getStartDate().isAfter(requestDTO.getEndDate())) {
            throw new InvalidRequestException(
                    "Start date cannot be after end date"
            );
        }

        long days = ChronoUnit.DAYS.between(
                requestDTO.getStartDate(),
                requestDTO.getEndDate()
        ) + 1;

        BigDecimal totalDays;

        if (Boolean.TRUE.equals(requestDTO.getHalfDay())) {

            if (!requestDTO.getStartDate().equals(
                    requestDTO.getEndDate()
            )) {

                throw new InvalidRequestException(
                        "Half-day leave must be for a single day"
                );
            }

            totalDays = BigDecimal.valueOf(0.5);

        } else {

            totalDays = BigDecimal.valueOf(days);
        }

        LeaveBalance leaveBalance =
                leaveBalanceRepository
                        .findByEmployeeIdAndLeaveTypeIdAndLeaveYearAndDeletedAtIsNull(
                                requestDTO.getEmployeeId(),
                                requestDTO.getLeaveTypeId(),
                                requestDTO.getStartDate().getYear()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Leave balance not found for employee"
                                )
                        );

        if (leaveBalance.getRemainingLeaves()
                .compareTo(totalDays) < 0) {

            BigDecimal availableBalance =
                    leaveBalance.getRemainingLeaves();

            BigDecimal lopDays =
                    totalDays.subtract(availableBalance);

            throw new InvalidRequestException(
                    "Insufficient leave balance. Available balance: "
                            + availableBalance
                            + " day(s). Please apply remaining "
                            + lopDays
                            + " day(s) as LOP."
            );
        }

        if (employee.getManagerId() == null) {

            throw new InvalidRequestException(
                    "Employee does not have manager assigned"
            );
        }

        getActiveEmployee(
                employee.getManagerId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId()
        );

        validateLeaveOverlap(
                employee.getReferenceId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId(),
                requestDTO.getStartDate(),
                requestDTO.getEndDate()
        );

        LeaveRequest leaveRequest =
                LeaveMapper.toLeaveRequestEntity(
                        requestDTO,
                        employee,
                        leaveType,
                        totalDays
                );

        leaveRequest.setCreatedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        LeaveRequest savedLeaveRequest =
                leaveRequestRepository.save(
                        leaveRequest
                );

        Employee manager =
                getActiveEmployee(
                        employee.getManagerId(),
                        requestDTO.getOrganizationId(),
                        requestDTO.getBranchId()
                );

        emailServiceInterface.sendLeaveAppliedEmail(
                manager.getEmail(),
                employee.getFirstName() + " " + employee.getLastName(),
                leaveType.getLeaveName(),
                requestDTO.getStartDate().toString(),
                requestDTO.getEndDate().toString()
        );

        notificationServiceInterface.createNotification(
                NotificationRequestDTO.builder()
                        .organizationId(
                                savedLeaveRequest.getOrganizationId()
                        )
                        .branchId(
                                savedLeaveRequest.getBranchId()
                        )
                        .employeeId(
                                manager.getReferenceId()
                        )
                        .title("Leave Request Submitted")
                        .message(
                                employee.getFirstName()
                                        + " submitted a leave request."
                        )
                        .createdBy(
                                currentUserServiceInterface.getCurrentUserId()
                        )
                        .build()
        );

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(
                                savedLeaveRequest.getOrganizationId()
                        )
                        .branchId(
                                savedLeaveRequest.getBranchId()
                        )
                        .performerId(
                                currentUserServiceInterface.getCurrentUserId()
                        )
                        .actionType("LEAVE_APPLIED")
                        .tableName("leave_request")
                        .recordId(
                                savedLeaveRequest.getReferenceId()
                        )
                        .build()
        );

        return buildLeaveRequestResponse(
                savedLeaveRequest
        );
    }
    private void deductPaidLeaveBalance(
            LeaveRequest leaveRequest,
            UUID reviewerUserId
    ) {

        Integer leaveYear = leaveRequest.getStartDate().getYear();

        LeaveBalance leaveBalance = leaveBalanceRepository
                .findByEmployeeIdAndLeaveTypeIdAndLeaveYearAndDeletedAtIsNull(
                        leaveRequest.getEmployeeId(),
                        leaveRequest.getLeaveTypeId(),
                        leaveYear
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leave balance not found for employee and leave type"
                ));

        if (leaveBalance.getRemainingLeaves().compareTo(leaveRequest.getTotalDays()) < 0) {
            throw new InvalidRequestException("Insufficient leave balance");
        }

        leaveBalance.setUsedLeaves(
                leaveBalance.getUsedLeaves().add(leaveRequest.getTotalDays())
        );

        leaveBalance.setRemainingLeaves(
                leaveBalance.getRemainingLeaves().subtract(leaveRequest.getTotalDays())
        );

        leaveBalance.setModifiedAt(LocalDateTime.now());
        leaveBalance.setModifiedBy(
                reviewerUserId
        );

        leaveBalanceRepository.save(leaveBalance);
    }

    private void validateLeaveOverlap(
            UUID employeeId,
            UUID organizationId,
            UUID branchId,
            java.time.LocalDate startDate,
            java.time.LocalDate endDate
    ) {

        List<LeaveRequest> existingLeaves =
                leaveRequestRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        );

        for (LeaveRequest existingLeave : existingLeaves) {

            if (existingLeave.getStatus() == LeaveRequest.LeaveStatus.REJECTED ||
                    existingLeave.getStatus() == LeaveRequest.LeaveStatus.CANCELLED) {
                continue;
            }

            boolean overlaps =
                    !startDate.isAfter(existingLeave.getEndDate()) &&
                            !endDate.isBefore(existingLeave.getStartDate());

            if (overlaps) {
                throw new DuplicateResourceException("Overlapping leave request already exists");
            }
        }
    }
    private Employee getActiveEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        Employee employee =
                employeeRepository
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

        if (employee.getStatus() != Employee.EmployeeStatus.ACTIVE) {

            throw new InvalidRequestException(
                    "Inactive employee cannot perform leave operations"
            );
        }

        return employee;
    }

    private LeaveRequest getActiveLeaveRequest(
            UUID leaveRequestId,
            UUID organizationId,
            UUID branchId
    ) {

        return leaveRequestRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        leaveRequestId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found"));
    }

    private LeaveRequestResponseDTO buildLeaveRequestResponse(LeaveRequest leaveRequest) {

        Employee employee = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        leaveRequest.getEmployeeId(),
                        leaveRequest.getOrganizationId(),
                        leaveRequest.getBranchId()
                )
                .orElse(null);

        Employee reviewer = leaveRequest.getReviewedBy() == null
                ? null
                : employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        leaveRequest.getReviewedBy(),
                        leaveRequest.getOrganizationId(),
                        leaveRequest.getBranchId()
                )
                .orElse(null);

        LeaveType leaveType = leaveTypeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        leaveRequest.getLeaveTypeId(),
                        leaveRequest.getOrganizationId(),
                        leaveRequest.getBranchId()
                )
                .orElse(null);

        return LeaveMapper.toLeaveRequestResponse(
                leaveRequest,
                employee,
                reviewer,
                leaveType
        );
    }



    @Override
    public LeaveRequestResponseDTO cancelLeave(
            UUID leaveRequestId,
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        LeaveRequest leaveRequest = getActiveLeaveRequest(
                leaveRequestId,
                organizationId,
                branchId
        );

        if (!leaveRequest.getEmployeeId().equals(employeeId)) {

            throw new InvalidRequestException(
                    "Only leave owner can cancel leave"
            );
        }

        if (leaveRequest.getStatus() ==
                LeaveRequest.LeaveStatus.REJECTED) {

            throw new InvalidRequestException(
                    "Rejected leave cannot be cancelled"
            );
        }

        if (leaveRequest.getStatus() ==
                LeaveRequest.LeaveStatus.CANCELLED) {

            throw new InvalidRequestException(
                    "Leave already cancelled"
            );
        }

        if (leaveRequest.getEndDate().isBefore(java.time.LocalDate.now())) {

            throw new InvalidRequestException(
                    "Past leave cannot be cancelled"
            );
        }


        List<Payroll> payrolls =
                payrollRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                leaveRequest.getEmployeeId(),
                                organizationId,
                                branchId
                        );

        boolean payrollLocked =
                payrolls.stream()
                        .anyMatch(payroll ->

                                leaveRequest.getStartDate()
                                        .compareTo(
                                                payroll.getPayPeriodEnd()
                                        ) <= 0

                                        &&

                                        leaveRequest.getEndDate()
                                                .compareTo(
                                                        payroll.getPayPeriodStart()
                                                ) >= 0

                                        &&

                                        (
                                                payroll.getStatus()
                                                        == Payroll.PayrollStatus.PROCESSED

                                                        ||

                                                        payroll.getStatus()
                                                                == Payroll.PayrollStatus.LOCKED

                                                        ||

                                                        payroll.getStatus()
                                                                == Payroll.PayrollStatus.PAID
                                        )
                        );

        if (payrollLocked) {

            throw new InvalidRequestException(
                    "Leave cannot be cancelled because payroll is already processed for selected dates"
            );
        }
//        if (leaveRequest.getStatus() ==
//                LeaveRequest.LeaveStatus.APPROVED) {
//
//            throw new InvalidRequestException(
//                    "Leave already approved"
//            );
//        }

        if (leaveRequest.getStatus() ==
                LeaveRequest.LeaveStatus.APPROVED) {

            restoreLeaveBalance(leaveRequest);
        }

        leaveRequest.setStatus(
                LeaveRequest.LeaveStatus.CANCELLED
        );

        leaveRequest.setModifiedAt(LocalDateTime.now());

        leaveRequest.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        LeaveRequest updatedLeaveRequest =
                leaveRequestRepository.save(leaveRequest);

        Employee employee = getActiveEmployee(
                updatedLeaveRequest.getEmployeeId(),
                organizationId,
                branchId
        );

        LeaveType leaveType = leaveTypeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        updatedLeaveRequest.getLeaveTypeId(),
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Leave type not found"
                        )
                );

        emailServiceInterface.sendLeaveCancelledEmail(
                employee.getEmail(),
                leaveType.getLeaveName(),
                updatedLeaveRequest.getStartDate().toString(),
                updatedLeaveRequest.getEndDate().toString()
        );

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(updatedLeaveRequest.getOrganizationId())
                        .branchId(updatedLeaveRequest.getBranchId())
                        .performerId(employeeId)
                        .actionType("CANCEL")
                        .tableName("leave_request")
                        .recordId(updatedLeaveRequest.getReferenceId())
                        .oldValues(Map.of(
                                "status", "APPROVED"
                        ))
                        .newValues(Map.of(
                                "status", "CANCELLED"
                        ))
                        .build()
        );

        notificationServiceInterface.createNotification(
                NotificationRequestDTO.builder()
                        .organizationId(updatedLeaveRequest.getOrganizationId())
                        .branchId(updatedLeaveRequest.getBranchId())
                        .employeeId(updatedLeaveRequest.getEmployeeId())
                        .title("Leave Cancelled")
                        .message("Your leave request has been cancelled.")
                        .createdBy(employeeId)
                        .build()
        );


        return buildLeaveRequestResponse(updatedLeaveRequest);



    }

    private void restoreLeaveBalance(
            LeaveRequest leaveRequest
    ) {

        LeaveBalance leaveBalance =
                leaveBalanceRepository
                        .findByEmployeeIdAndLeaveTypeIdAndLeaveYearAndDeletedAtIsNull(
                                leaveRequest.getEmployeeId(),
                                leaveRequest.getLeaveTypeId(),
                                leaveRequest.getStartDate().getYear()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Leave balance not found"
                                )
                        );

        leaveBalance.setUsedLeaves(
                leaveBalance.getUsedLeaves()
                        .subtract(leaveRequest.getTotalDays())
        );

        leaveBalance.setRemainingLeaves(
                leaveBalance.getRemainingLeaves()
                        .add(leaveRequest.getTotalDays())
        );

        leaveBalance.setModifiedAt(
                LocalDateTime.now()
        );

        leaveBalance.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        leaveBalanceRepository.save(
                leaveBalance
        );
    }


    @Override
    public Page<LeaveRequestResponseDTO> getLeaveRequests(

            UUID organizationId,

            UUID branchId,

            UUID employeeId,

            UUID leaveTypeId,

            LeaveRequest.LeaveStatus status,

            LocalDate startDate,

            LocalDate endDate,

            int page,

            int size,

            String sortBy,

            String sortDir
    ) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<LeaveRequest> leaveRequestPage =
                leaveRequestRepository
                        .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                organizationId,
                                branchId,
                                pageable
                        );

        List<LeaveRequest> filteredLeaves =
                leaveRequestPage.getContent()
                        .stream()

                        .filter(leaveRequest ->

                                employeeId == null ||

                                        leaveRequest.getEmployeeId()
                                                .equals(employeeId)
                        )

                        .filter(leaveRequest ->

                                leaveTypeId == null ||

                                        leaveRequest.getLeaveTypeId()
                                                .equals(leaveTypeId)
                        )

                        .filter(leaveRequest ->

                                status == null ||

                                        leaveRequest.getStatus()
                                                .equals(status)
                        )

                        .filter(leaveRequest -> {

                            if (startDate == null || endDate == null) {
                                return true;
                            }

                            return !leaveRequest.getStartDate()
                                    .isBefore(startDate)

                                    &&

                                    !leaveRequest.getEndDate()
                                            .isAfter(endDate);
                        })

                        .collect(Collectors.toList());

        List<LeaveRequestResponseDTO> responseList =
                filteredLeaves.stream()
                        .map(this::buildLeaveRequestResponse)
                        .toList();

        return new PageImpl<>(
                responseList,
                pageable,
                responseList.size()
        );
    }

    @Override
    public LeaveAnalyticsResponseDTO getLeaveAnalytics(

            UUID organizationId,

            UUID branchId
    ) {

        long totalLeaves =
                leaveRequestRepository
                        .countByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                organizationId,
                                branchId
                        );

        long approvedLeaves =
                leaveRequestRepository
                        .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                organizationId,
                                branchId,
                                LeaveRequest.LeaveStatus.APPROVED
                        );

        long rejectedLeaves =
                leaveRequestRepository
                        .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                organizationId,
                                branchId,
                                LeaveRequest.LeaveStatus.REJECTED
                        );

        long cancelledLeaves =
                leaveRequestRepository
                        .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                organizationId,
                                branchId,
                                LeaveRequest.LeaveStatus.CANCELLED
                        );

        long pendingLeaves =
                leaveRequestRepository
                        .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                organizationId,
                                branchId,
                                LeaveRequest.LeaveStatus.APPLIED
                        );

        return LeaveAnalyticsResponseDTO.builder()
                .totalLeaves(totalLeaves)
                .approvedLeaves(approvedLeaves)
                .rejectedLeaves(rejectedLeaves)
                .cancelledLeaves(cancelledLeaves)
                .pendingLeaves(pendingLeaves)
                .build();
    }
}
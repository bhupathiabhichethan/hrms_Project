package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.LeaveBalanceRequestDTO;
import com.hrms.hrms_backend.dto.response.LeaveBalanceResponseDTO;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.LeaveBalance;
import com.hrms.hrms_backend.entity.LeaveType;
import com.hrms.hrms_backend.exception.DuplicateResourceException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.LeaveBalanceMapper;
import com.hrms.hrms_backend.repository.EmployeeRepository;
import com.hrms.hrms_backend.repository.LeaveBalanceRepository;
import com.hrms.hrms_backend.repository.LeaveTypeRepository;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;
import com.hrms.hrms_backend.service.interfaces.LeaveBalanceServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeaveBalanceServiceImplementation
        implements LeaveBalanceServiceInterface {

    private final LeaveBalanceRepository leaveBalanceRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final CurrentUserServiceInterface currentUserServiceInterface;

    @Override
    public List<LeaveBalanceResponseDTO> createLeaveBalances(
            List<LeaveBalanceRequestDTO> requestDTOs
    ) {

        return requestDTOs.stream()
                .map(this::createSingleLeaveBalance)
                .toList();
    }

    @Override
    public List<LeaveBalanceResponseDTO> getEmployeeLeaveBalances(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        getActiveEmployee(employeeId, organizationId, branchId);

        return leaveBalanceRepository
                .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildLeaveBalanceResponse)
                .toList();
    }

    private LeaveBalanceResponseDTO createSingleLeaveBalance(
            LeaveBalanceRequestDTO requestDTO
    ) {

        requestDTO.setCreatedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        Employee employee = getActiveEmployee(
                requestDTO.getEmployeeId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId()
        );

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

        boolean alreadyExists =
                leaveBalanceRepository
                        .findByEmployeeIdAndLeaveTypeIdAndLeaveYearAndDeletedAtIsNull(
                                requestDTO.getEmployeeId(),
                                requestDTO.getLeaveTypeId(),
                                requestDTO.getLeaveYear()
                        )
                        .isPresent();

        if (alreadyExists) {

            throw new DuplicateResourceException(
                    "Leave balance already exists for employee, leave type, and year"
            );
        }

        LeaveBalance leaveBalance =
                LeaveBalanceMapper.toLeaveBalanceEntity(
                        requestDTO
                );

        leaveBalance.setCreatedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        LeaveBalance savedLeaveBalance =
                leaveBalanceRepository.save(
                        leaveBalance
                );

        return LeaveBalanceMapper.toLeaveBalanceResponse(
                savedLeaveBalance,
                employee,
                leaveType
        );
    }

    private Employee getActiveEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        return employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("Employee not found"));
    }

    private LeaveBalanceResponseDTO buildLeaveBalanceResponse(
            LeaveBalance leaveBalance
    ) {

        Employee employee = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        leaveBalance.getEmployeeId(),
                        leaveBalance.getOrganizationId(),
                        leaveBalance.getBranchId()
                )
                .orElse(null);

        LeaveType leaveType = leaveTypeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        leaveBalance.getLeaveTypeId(),
                        leaveBalance.getOrganizationId(),
                        leaveBalance.getBranchId()
                )
                .orElse(null);

        return LeaveBalanceMapper.toLeaveBalanceResponse(
                leaveBalance,
                employee,
                leaveType
        );
    }



    @Override
    public void autoCreditMonthlyLeaves() {

        int currentYear = LocalDate.now().getYear();

        List<Employee> employees = employeeRepository.findAll();

        List<LeaveType> leaveTypes = leaveTypeRepository.findAll();

        for (Employee employee : employees) {

            if (employee.getDeletedAt() != null) {
                continue;
            }

            for (LeaveType leaveType : leaveTypes) {

                if (leaveType.getDeletedAt() != null) {
                    continue;
                }

                if (!Boolean.TRUE.equals(
                        leaveType.getAutoCreditEnabled()
                )) {
                    continue;
                }

                LeaveBalance leaveBalance =
                        leaveBalanceRepository
                                .findByEmployeeIdAndLeaveTypeIdAndLeaveYearAndDeletedAtIsNull(
                                        employee.getReferenceId(),
                                        leaveType.getReferenceId(),
                                        currentYear
                                )
                                .orElseGet(() -> createYearlyLeaveBalance(
                                        employee,
                                        leaveType,
                                        currentYear
                                ));

                BigDecimal monthlyCredit =
                        leaveType.getMonthlyCredit() == null
                                ? BigDecimal.ZERO
                                : leaveType.getMonthlyCredit();

                leaveBalance.setCreditedLeaves(
                        leaveBalance.getCreditedLeaves()
                                .add(monthlyCredit)
                );

                leaveBalance.setRemainingLeaves(
                        leaveBalance.getRemainingLeaves()
                                .add(monthlyCredit)
                );

                leaveBalanceRepository.save(leaveBalance);
            }
        }
    }

    private LeaveBalance createYearlyLeaveBalance(
            Employee employee,
            LeaveType leaveType,
            int year
    ) {

        BigDecimal yearlyCredit =
                leaveType.getYearlyCredit() == null
                        ? BigDecimal.ZERO
                        : leaveType.getYearlyCredit();

        LeaveBalance leaveBalance = LeaveBalance.builder()
                .organizationId(employee.getOrganizationId())
                .branchId(employee.getBranchId())
                .employeeId(employee.getReferenceId())
                .leaveTypeId(leaveType.getReferenceId())
                .leaveYear(year)
                .openingBalance(yearlyCredit)
                .creditedLeaves(BigDecimal.ZERO)
                .usedLeaves(BigDecimal.ZERO)
                .remainingLeaves(yearlyCredit)
                .carryForwardedLeaves(BigDecimal.ZERO)
                .encashableLeaves(BigDecimal.ZERO)
                .build();

        return leaveBalanceRepository.save(leaveBalance);
    }



    @Override
    public void processYearEndCarryForward() {

        int currentYear = LocalDate.now().getYear();

        int previousYear = currentYear - 1;

        List<LeaveBalance> previousYearBalances =
                leaveBalanceRepository.findAll();

        for (LeaveBalance oldBalance : previousYearBalances) {

            if (oldBalance.getDeletedAt() != null) {
                continue;
            }

            if (!oldBalance.getLeaveYear().equals(previousYear)) {
                continue;
            }

            LeaveType leaveType = leaveTypeRepository
                    .findById(oldBalance.getLeaveTypeId())
                    .orElse(null);

            if (leaveType == null) {
                continue;
            }

            if (!Boolean.TRUE.equals(
                    leaveType.getCarryForwardAllowed()
            )) {
                continue;
            }

            BigDecimal carryForwardAmount =
                    oldBalance.getRemainingLeaves();

            BigDecimal maxCarryForward =
                    leaveType.getMaxCarryForwardDays();

            if (maxCarryForward != null &&
                    carryForwardAmount.compareTo(maxCarryForward) > 0) {

                carryForwardAmount = maxCarryForward;
            }

            LeaveBalance nextYearBalance =
                    leaveBalanceRepository
                            .findByEmployeeIdAndLeaveTypeIdAndLeaveYearAndDeletedAtIsNull(
                                    oldBalance.getEmployeeId(),
                                    oldBalance.getLeaveTypeId(),
                                    currentYear
                            )
                            .orElseGet(() -> createYearlyLeaveBalance(
                                    employeeRepository.findById(
                                            oldBalance.getEmployeeId()
                                    ).orElseThrow(),
                                    leaveType,
                                    currentYear
                            ));

            nextYearBalance.setCarryForwardedLeaves(
                    nextYearBalance.getCarryForwardedLeaves()
                            .add(carryForwardAmount)
            );

            nextYearBalance.setRemainingLeaves(
                    nextYearBalance.getRemainingLeaves()
                            .add(carryForwardAmount)
            );

            leaveBalanceRepository.save(nextYearBalance);
        }
    }
}
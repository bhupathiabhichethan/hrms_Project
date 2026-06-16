package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.LeaveBalanceRequestDTO;
import com.hrms.hrms_backend.dto.response.LeaveBalanceResponseDTO;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.LeaveBalance;
import com.hrms.hrms_backend.entity.LeaveType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class LeaveBalanceMapper {

    public static LeaveBalance toLeaveBalanceEntity(
            LeaveBalanceRequestDTO requestDTO
    ) {

        BigDecimal openingBalance =
                requestDTO.getOpeningBalance() == null
                        ? BigDecimal.ZERO
                        : requestDTO.getOpeningBalance();

        BigDecimal creditedLeaves =
                requestDTO.getCreditedLeaves() == null
                        ? BigDecimal.ZERO
                        : requestDTO.getCreditedLeaves();

        BigDecimal carryForwardedLeaves =
                requestDTO.getCarryForwardedLeaves() == null
                        ? BigDecimal.ZERO
                        : requestDTO.getCarryForwardedLeaves();

        BigDecimal totalBalance =
                openingBalance
                        .add(creditedLeaves)
                        .add(carryForwardedLeaves);

        return LeaveBalance.builder()
                .organizationId(requestDTO.getOrganizationId())
                .branchId(requestDTO.getBranchId())
                .employeeId(requestDTO.getEmployeeId())
                .leaveTypeId(requestDTO.getLeaveTypeId())
                .leaveYear(requestDTO.getLeaveYear())
                .openingBalance(openingBalance)
                .creditedLeaves(creditedLeaves)
                .usedLeaves(BigDecimal.ZERO)
                .remainingLeaves(totalBalance)
                .carryForwardedLeaves(carryForwardedLeaves)
                .encashableLeaves(
                        requestDTO.getEncashableLeaves() == null
                                ? BigDecimal.ZERO
                                : requestDTO.getEncashableLeaves()
                )
                .createdAt(LocalDateTime.now())
//                .createdBy(requestDTO.getCreatedBy())
                .build();
    }

    public static LeaveBalanceResponseDTO toLeaveBalanceResponse(
            LeaveBalance leaveBalance,
            Employee employee,
            LeaveType leaveType
    ) {

        return LeaveBalanceResponseDTO.builder()
                .referenceId(leaveBalance.getReferenceId())
                .organizationId(leaveBalance.getOrganizationId())
                .branchId(leaveBalance.getBranchId())

                .employeeId(
                        employee != null
                                ? employee.getReferenceId()
                                : null
                )

                .employeeName(
                        employee != null
                                ? employee.getFirstName() + " " + employee.getLastName()
                                : null
                )

                .employeeCode(
                        employee != null
                                ? employee.getEmployeeCode()
                                : null
                )

                .leaveTypeId(
                        leaveType != null
                                ? leaveType.getReferenceId()
                                : null
                )

                .leaveTypeName(
                        leaveType != null
                                ? leaveType.getLeaveName()
                                : null
                )

                .leaveTypeCode(
                        leaveType != null
                                ? leaveType.getLeaveCode()
                                : null
                )

                .leaveYear(leaveBalance.getLeaveYear())

                .openingBalance(leaveBalance.getOpeningBalance())
                .creditedLeaves(leaveBalance.getCreditedLeaves())
                .usedLeaves(leaveBalance.getUsedLeaves())
                .remainingLeaves(leaveBalance.getRemainingLeaves())
                .carryForwardedLeaves(leaveBalance.getCarryForwardedLeaves())
                .encashableLeaves(leaveBalance.getEncashableLeaves())

                .createdAt(leaveBalance.getCreatedAt())
                .modifiedAt(leaveBalance.getModifiedAt())
                .build();
    }
}
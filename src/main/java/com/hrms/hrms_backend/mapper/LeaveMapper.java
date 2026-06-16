package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.LeaveRequestApplyDTO;
import com.hrms.hrms_backend.dto.request.LeaveTypeRequestDTO;
import com.hrms.hrms_backend.dto.response.LeaveRequestResponseDTO;
import com.hrms.hrms_backend.dto.response.LeaveTypeResponseDTO;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.LeaveRequest;
import com.hrms.hrms_backend.entity.LeaveType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class LeaveMapper {

    private LeaveMapper() {
    }

    public static LeaveType toLeaveTypeEntity(LeaveTypeRequestDTO dto) {
        return LeaveType.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .leaveName(dto.getLeaveName())
                .leaveCode(dto.getLeaveCode())
                .daysAllowed(dto.getDaysAllowed())
                .carryForwardAllowed(dto.getCarryForwardAllowed())
                .encashmentAllowed(dto.getEncashmentAllowed())
                .maxCarryForwardDays(dto.getMaxCarryForwardDays())
                .paidLeave(dto.getPaidLeave())
                .monthlyCredit(dto.getMonthlyCredit())
                .yearlyCredit(dto.getYearlyCredit())
                .autoCreditEnabled(dto.getAutoCreditEnabled())
                .createdAt(LocalDateTime.now())
//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static LeaveTypeResponseDTO toLeaveTypeResponse(LeaveType leaveType) {
        return LeaveTypeResponseDTO.builder()
                .referenceId(leaveType.getReferenceId())
                .organizationId(leaveType.getOrganizationId())
                .branchId(leaveType.getBranchId())
                .leaveName(leaveType.getLeaveName())
                .leaveCode(leaveType.getLeaveCode())
                .daysAllowed(leaveType.getDaysAllowed())
                .paidLeave(leaveType.getPaidLeave())
                .monthlyCredit(leaveType.getMonthlyCredit())
                .yearlyCredit(leaveType.getYearlyCredit())
                .autoCreditEnabled(leaveType.getAutoCreditEnabled())
                .carryForwardAllowed(leaveType.getCarryForwardAllowed())
                .encashmentAllowed(leaveType.getEncashmentAllowed())
                .maxCarryForwardDays(leaveType.getMaxCarryForwardDays())
                .createdAt(leaveType.getCreatedAt())
                .modifiedAt(leaveType.getModifiedAt())
                .build();
    }

    public static LeaveRequest toLeaveRequestEntity(
            LeaveRequestApplyDTO dto,
            Employee employee,
            LeaveType leaveType,
            BigDecimal totalDays
    ) {
        return LeaveRequest.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .employeeId(employee.getReferenceId())
                .leaveTypeId(leaveType.getReferenceId())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .totalDays(totalDays)
                .reason(dto.getReason())
                .status(LeaveRequest.LeaveStatus.APPLIED)
                .halfDay(dto.getHalfDay())
                .createdAt(LocalDateTime.now())
//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static LeaveRequestResponseDTO toLeaveRequestResponse(
            LeaveRequest leaveRequest,
            Employee employee,
            Employee reviewer,
            LeaveType leaveType
    ) {
        return LeaveRequestResponseDTO.builder()
                .referenceId(leaveRequest.getReferenceId())
                .organizationId(leaveRequest.getOrganizationId())
                .branchId(leaveRequest.getBranchId())
                .employeeId(leaveRequest.getEmployeeId())
                .employeeName(employee != null ? getFullName(employee) : null)
                .employeeCode(employee != null ? employee.getEmployeeCode() : null)
                .leaveTypeId(leaveRequest.getLeaveTypeId())
                .leaveName(leaveType != null ? leaveType.getLeaveName() : null)
                .leaveCode(leaveType != null ? leaveType.getLeaveCode() : null)
                .startDate(leaveRequest.getStartDate())
                .endDate(leaveRequest.getEndDate())
                .totalDays(leaveRequest.getTotalDays())
                .reason(leaveRequest.getReason())
                .status(leaveRequest.getStatus())
                .halfDay(leaveRequest.getHalfDay())
                .reviewedBy(leaveRequest.getReviewedBy())
                .reviewerName(reviewer != null ? getFullName(reviewer) : null)
                .reviewerComments(leaveRequest.getReviewerComments())
                .createdAt(leaveRequest.getCreatedAt())
                .modifiedAt(leaveRequest.getModifiedAt())
                .build();
    }

    private static String getFullName(Employee employee) {
        return employee.getLastName() == null
                ? employee.getFirstName()
                : employee.getFirstName() + " " + employee.getLastName();
    }
}
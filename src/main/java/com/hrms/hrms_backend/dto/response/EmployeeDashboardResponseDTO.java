package com.hrms.hrms_backend.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDashboardResponseDTO {

    private UUID employeeId;

    private String employeeName;

    private String employeeCode;

    private Integer totalAttendanceRecords;

    private Integer presentDays;

    private Integer absentDays;

    private Integer leaveDays;

    private BigDecimal totalRemainingLeaves;

    private List<LeaveBalanceResponseDTO> leaveBalances;

    private Integer unreadNotifications;

    private BigDecimal latestNetSalary;

    private String latestPayrollStatus;

    private Double latestPerformanceRating;

    private String performanceRatingBand;

    private Long totalGoals;

    private Long completedGoals;

    private Long inProgressGoals;

    private String performanceReviewStatus;

    private Long activeDevelopmentPlans;
}
package com.hrms.hrms_backend.dto.response;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceDashboardResponseDTO {

    private Long totalGoals;

    private Long completedGoals;

    private Long inProgressGoals;

    private Long totalReviews;

    private Long finalizedReviews;

    private Long pendingReviews;

    private Double averageRating;

    private Long outstandingEmployees;
    private Long exceedsExpectationEmployees;
    private Long meetsExpectationEmployees;
    private Long needsImprovementEmployees;
    private Long unsatisfactoryEmployees;
    private String organizationPerformanceStatus;
    private Long activeDevelopmentPlans;

    private Long completedDevelopmentPlans;


    private String topPerformerName;

    private Double topPerformerRating;
    private Double goalCompletionRate;
    private List<EmployeePerformanceDashboardResponseDTO>
            employeePerformanceSummary;
}
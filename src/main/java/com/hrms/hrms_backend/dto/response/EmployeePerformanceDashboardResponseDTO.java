package com.hrms.hrms_backend.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeePerformanceDashboardResponseDTO {

    private UUID employeeId;

    private String employeeName;

    private Double finalRating;

    private String ratingBand;

    private Double goalKpiScore;

    private Long totalGoals;

    private Long completedGoals;

    private Long inProgressGoals;

    private String reviewStatus;

    private Long activeDevelopmentPlans;

    private Long completedDevelopmentPlans;
}
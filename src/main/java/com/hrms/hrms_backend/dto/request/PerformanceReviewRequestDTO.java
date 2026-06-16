package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.PerformanceReview;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceReviewRequestDTO {

    private UUID organizationId;
    private UUID branchId;

    private UUID employeeId;
    private UUID reviewCycleId;
    private UUID reviewerEmployeeId;

    private Double selfRating;
    private Double managerRating;
    private Double finalRating;

    private String strengths;
    private String areasOfImprovement;
    private String reviewComments;

    private PerformanceReview.ReviewStatus reviewStatus;

//    private UUID createdBy;
}
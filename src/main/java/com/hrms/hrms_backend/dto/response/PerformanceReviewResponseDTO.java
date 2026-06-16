package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.PerformanceReview;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceReviewResponseDTO {

    private UUID referenceId;

    private UUID organizationId;
    private UUID branchId;

    private UUID employeeId;
    private String employeeName;

    private UUID reviewCycleId;
    private String reviewCycleName;

    private UUID reviewerEmployeeId;
    private String reviewerEmployeeName;

    private Double selfRating;
    private Double managerRating;
    private Double finalRating;
    private Double goalKpiScore;
    private String ratingBand;

    private String strengths;
    private String areasOfImprovement;
    private String reviewComments;

    private PerformanceReview.ReviewStatus reviewStatus;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    private UUID createdBy;

    private UUID modifiedBy;
}
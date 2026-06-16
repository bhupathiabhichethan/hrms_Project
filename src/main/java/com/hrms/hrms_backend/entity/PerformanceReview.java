package com.hrms.hrms_backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "performance_review")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceReview {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "reference_id", updatable = false, nullable = false)
    private UUID referenceId;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "branch_id", nullable = false)
    private UUID branchId;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "review_cycle_id", nullable = false)
    private UUID reviewCycleId;

    @Column(name = "reviewer_employee_id", nullable = false)
    private UUID reviewerEmployeeId;

    @Column(name = "self_rating")
    private Double selfRating;

    @Column(name = "manager_rating")
    private Double managerRating;

    @Column(name = "final_rating")
    private Double finalRating;

    @Column(name = "goal_kpi_score")
    private Double goalKpiScore;

    @Column(name = "rating_band")
    private String ratingBand;

    @Column(name = "strengths", columnDefinition = "TEXT")
    private String strengths;

    @Column(name = "areas_of_improvement", columnDefinition = "TEXT")
    private String areasOfImprovement;

    @Column(name = "review_comments", columnDefinition = "TEXT")
    private String reviewComments;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_status", nullable = false)
    private ReviewStatus reviewStatus;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "modified_by")
    private UUID modifiedBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "modified_at")
    private LocalDateTime modifiedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();

        if (reviewStatus == null) {
            reviewStatus = ReviewStatus.DRAFT;
        }
    }

    @PreUpdate
    public void preUpdate() {
        modifiedAt = LocalDateTime.now();
    }

    public enum ReviewStatus {
        DRAFT,
        SELF_SUBMITTED,
        MANAGER_REVIEW,
        FINALIZED,
        REJECTED
    }
}
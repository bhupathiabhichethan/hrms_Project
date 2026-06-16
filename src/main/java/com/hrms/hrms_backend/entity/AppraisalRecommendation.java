package com.hrms.hrms_backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "appraisal_recommendation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppraisalRecommendation {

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

    @Column(name = "performance_review_id", nullable = false)
    private UUID performanceReviewId;

    @Column(name = "current_salary", nullable = false)
    private BigDecimal currentSalary;

    @Column(name = "recommended_increment_percent", nullable = false)
    private BigDecimal recommendedIncrementPercent;

    @Column(name = "recommended_increment_amount", nullable = false)
    private BigDecimal recommendedIncrementAmount;

    @Column(name = "recommended_salary", nullable = false)
    private BigDecimal recommendedSalary;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RecommendationStatus status;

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

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        if (status == null) {
            status = RecommendationStatus.GENERATED;
        }
    }

    @PreUpdate
    public void preUpdate() {
        modifiedAt = LocalDateTime.now();
    }

    public enum RecommendationStatus {
        GENERATED,
        MANAGER_APPROVED,
        HR_APPROVED,
        APPLIED,
        REJECTED
    }
}
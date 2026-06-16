package com.hrms.hrms_backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "goal")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Goal {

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

    @Column(name = "review_cycle_id")
    private UUID reviewCycleId;

    @Column(name = "goal_type", nullable = false)
    private String goalType;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description")
    private String description;

    @Column(name = "target_value")
    private BigDecimal targetValue;

    @Column(name = "achieved_value")
    private BigDecimal achievedValue;

    @Column(name = "weight")
    private BigDecimal weight;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private GoalStatus status;

    @Column(name = "completion_percent")
    private BigDecimal completionPercent;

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

        if (status == null) {
            status = GoalStatus.DRAFT;
        }

        if (completionPercent == null) {
            completionPercent = BigDecimal.ZERO;
        }

        if (achievedValue == null) {
            achievedValue = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    public void preUpdate() {
        modifiedAt = LocalDateTime.now();
    }

    public enum GoalStatus {
        DRAFT,
        SUBMITTED,
        APPROVED,
        IN_PROGRESS,
        COMPLETED,
        REJECTED,
        CANCELLED
    }
}
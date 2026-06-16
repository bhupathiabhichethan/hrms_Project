package com.hrms.hrms_backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "separation_request")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeparationRequest {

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

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "separation_type", nullable = false, columnDefinition = "separation_type")
    private SeparationType separationType;

    @Column(name = "resignation_date", nullable = false)
    private LocalDate resignationDate;

    @Column(name = "requested_last_working_date", nullable = false)
    private LocalDate requestedLastWorkingDate;

    @Column(name = "approved_last_working_date")
    private LocalDate approvedLastWorkingDate;

    @Column(name = "reason")
    private String reason;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", nullable = false, columnDefinition = "separation_status")
    private SeparationStatus status;

    @Column(name = "manager_id")
    private UUID managerId;

    @Column(name = "manager_comments")
    private String managerComments;

    @Column(name = "manager_reviewed_at")
    private LocalDateTime managerReviewedAt;

    @Column(name = "hr_id")
    private UUID hrId;

    @Column(name = "hr_comments")
    private String hrComments;

    @Column(name = "hr_reviewed_at")
    private LocalDateTime hrReviewedAt;

    @Column(name = "asset_clearance_completed")
    private Boolean assetClearanceCompleted;

    @Column(name = "final_settlement_completed")
    private Boolean finalSettlementCompleted;

    @Column(name = "exit_interview_completed")
    private Boolean exitInterviewCompleted;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "modified_at")
    private LocalDateTime modifiedAt;

    @Column(name = "modified_by")
    private UUID modifiedBy;

    @PrePersist
    public void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        if (status == null) {
            status = SeparationStatus.REQUESTED;
        }

        if (assetClearanceCompleted == null) {
            assetClearanceCompleted = false;
        }

        if (finalSettlementCompleted == null) {
            finalSettlementCompleted = false;
        }

        if (exitInterviewCompleted == null) {
            exitInterviewCompleted = false;
        }
    }

    @PreUpdate
    public void onUpdate() {
        modifiedAt = LocalDateTime.now();
    }

    public enum SeparationType {
        RESIGNATION,
        TERMINATION,
        RETIREMENT,
        CONTRACT_END
    }

    public enum SeparationStatus {
        REQUESTED,
        MANAGER_APPROVED,
        HR_APPROVED,
        REJECTED,
        EXIT_COMPLETED
    }
}
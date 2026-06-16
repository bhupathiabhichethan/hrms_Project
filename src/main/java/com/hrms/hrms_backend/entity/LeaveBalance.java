package com.hrms.hrms_backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "leave_balance")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveBalance {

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

    @Column(name = "leave_type_id", nullable = false)
    private UUID leaveTypeId;

    @Column(name = "leave_year", nullable = false)
    private Integer leaveYear;

    @Column(name = "opening_balance", nullable = false)
    private BigDecimal openingBalance;

    @Column(name = "credited_leaves", nullable = false)
    private BigDecimal creditedLeaves;

    @Column(name = "used_leaves", nullable = false)
    private BigDecimal usedLeaves;

    @Column(name = "remaining_leaves", nullable = false)
    private BigDecimal remainingLeaves;

    @Column(name = "carry_forwarded_leaves")
    private BigDecimal carryForwardedLeaves;

    @Column(name = "encashable_leaves")
    private BigDecimal encashableLeaves;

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

        if (openingBalance == null) {
            openingBalance = BigDecimal.ZERO;
        }

        if (creditedLeaves == null) {
            creditedLeaves = BigDecimal.ZERO;
        }

        if (usedLeaves == null) {
            usedLeaves = BigDecimal.ZERO;
        }

        if (remainingLeaves == null) {
            remainingLeaves = BigDecimal.ZERO;
        }

        if (carryForwardedLeaves == null) {
            carryForwardedLeaves = BigDecimal.ZERO;
        }

        if (encashableLeaves == null) {
            encashableLeaves = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    public void onUpdate() {
        modifiedAt = LocalDateTime.now();
    }
}
package com.hrms.hrms_backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "leave_type")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveType {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "reference_id", updatable = false, nullable = false)
    private UUID referenceId;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "branch_id", nullable = false)
    private UUID branchId;

    @Column(name = "leave_name", nullable = false)
    private String leaveName;

    @Column(name = "leave_code")
    private String leaveCode;

    @Column(name = "days_allowed")
    private BigDecimal daysAllowed;

    @Column(name = "carry_forward_allowed")
    private Boolean carryForwardAllowed;

    @Column(name = "encashment_allowed")
    private Boolean encashmentAllowed;

    @Column(name = "max_carry_forward_days")
    private BigDecimal maxCarryForwardDays;

    // IMPORTANT FOR PAYROLL
    // true  = salary will NOT be deducted
    // false = salary WILL be deducted as unpaid leave / LOP
    @Column(name = "paid_leave")
    private Boolean paidLeave;


    @Column(name = "monthly_credit")
    private BigDecimal monthlyCredit;

    @Column(name = "yearly_credit")
    private BigDecimal yearlyCredit;

    @Column(name = "auto_credit_enabled")
    private Boolean autoCreditEnabled;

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

        if (daysAllowed == null) {
            daysAllowed = BigDecimal.ZERO;
        }

        if (carryForwardAllowed == null) {
            carryForwardAllowed = false;
        }

        if (encashmentAllowed == null) {
            encashmentAllowed = false;
        }

        if (paidLeave == null) {
            paidLeave = true;
        }


        if (monthlyCredit == null) {
            monthlyCredit = BigDecimal.ZERO;
        }

        if (yearlyCredit == null) {
            yearlyCredit = BigDecimal.ZERO;
        }

        if (autoCreditEnabled == null) {
            autoCreditEnabled = false;
        }
    }

    @PreUpdate
    public void onUpdate() {
        modifiedAt = LocalDateTime.now();
    }
}
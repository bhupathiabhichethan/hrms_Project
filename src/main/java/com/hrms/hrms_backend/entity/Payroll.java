package com.hrms.hrms_backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payroll")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payroll {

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

    @Column(name = "pay_cycle_id")
    private UUID payCycleId;

    @Column(name = "pay_period_start", nullable = false)
    private LocalDate payPeriodStart;

    @Column(name = "pay_period_end", nullable = false)
    private LocalDate payPeriodEnd;

    // ================= SALARY AMOUNTS =================

    @Column(name = "gross_salary", nullable = false)
    private BigDecimal grossSalary;

    @Column(name = "total_deductions")
    private BigDecimal totalDeductions;

    @Column(name = "net_salary", nullable = false)
    private BigDecimal netSalary;

    // ================= ATTENDANCE + LEAVE PAYROLL BREAKDOWN =================

    @Column(name = "present_days")
    private BigDecimal presentDays;

    @Column(name = "absent_days")
    private BigDecimal absentDays;

    @Column(name = "paid_leave_days")
    private BigDecimal paidLeaveDays;

    @Column(name = "unpaid_leave_days")
    private BigDecimal unpaidLeaveDays;

    @Column(name = "payable_days")
    private BigDecimal payableDays;

    @Column(name = "lop_days")
    private BigDecimal lopDays;

    @Column(name = "lop_deduction")
    private BigDecimal lopDeduction;

    @Column(name = "overtime_hours")
    private BigDecimal overtimeHours;

    @Column(name = "overtime_amount")
    private BigDecimal overtimeAmount;

    // ================= OFF CYCLE =================

    @Column(name = "is_off_cycle")
    private Boolean isOffCycle;

    @Column(name = "off_cycle_reason")
    private String offCycleReason;

    @Column(name = "cancel_reason")
    private String cancelReason;

    @Column(name = "bank_reference_no")
    private String bankReferenceNo;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", nullable = false, columnDefinition = "payroll_status")
    private PayrollStatus status;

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
        if (createdAt == null) createdAt = LocalDateTime.now();

        if (grossSalary == null) grossSalary = BigDecimal.ZERO;
        if (totalDeductions == null) totalDeductions = BigDecimal.ZERO;
        if (netSalary == null) netSalary = BigDecimal.ZERO;
        if (presentDays == null) presentDays = BigDecimal.ZERO;
        if (absentDays == null) absentDays = BigDecimal.ZERO;
        if (paidLeaveDays == null) paidLeaveDays = BigDecimal.ZERO;
        if (unpaidLeaveDays == null) unpaidLeaveDays = BigDecimal.ZERO;
        if (payableDays == null) payableDays = BigDecimal.ZERO;
        if (lopDays == null) lopDays = BigDecimal.ZERO;

        if (lopDeduction == null) lopDeduction = BigDecimal.ZERO;
        if (overtimeHours == null) overtimeHours = BigDecimal.ZERO;
        if (overtimeAmount == null) overtimeAmount = BigDecimal.ZERO;

        if (isOffCycle == null) isOffCycle = false;
        if (status == null) status = PayrollStatus.DRAFT;
    }



    @PreUpdate
    public void onUpdate() {
        modifiedAt = LocalDateTime.now();
    }

    public enum PayrollStatus {

        DRAFT,

        PROCESSING,

        PROCESSED,

        LOCKED,

        PAID,

        CANCELLED
    }
}
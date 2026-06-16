package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.Payroll;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollResponseDTO {

    private UUID referenceId;
    private UUID organizationId;
    private UUID branchId;

    private UUID employeeId;
    private String employeeName;
    private String employeeCode;

    private UUID payCycleId;
    private String payCycleName;

    private LocalDate payPeriodStart;
    private LocalDate payPeriodEnd;

    private BigDecimal grossSalary;
    private BigDecimal totalDeductions;
    private BigDecimal netSalary;

    private Boolean isOffCycle;
    private String offCycleReason;
    private String bankReferenceNo;

    private BigDecimal presentDays;
    private BigDecimal absentDays;
    private BigDecimal paidLeaveDays;
    private BigDecimal unpaidLeaveDays;
    private BigDecimal payableDays;
    private BigDecimal lopDays;

    private BigDecimal lopDeduction;
    private BigDecimal overtimeHours;
    private BigDecimal overtimeAmount;
    private List<PayrollItemResponseDTO> payrollItems;
    private LocalDateTime processedAt;
    private Payroll.PayrollStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    private UUID createdBy;
    private UUID modifiedBy;
}
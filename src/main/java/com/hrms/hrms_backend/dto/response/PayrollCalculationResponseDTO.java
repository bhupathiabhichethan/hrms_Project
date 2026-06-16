package com.hrms.hrms_backend.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollCalculationResponseDTO {

    private BigDecimal grossSalary;
    private BigDecimal totalDeductions;
    private BigDecimal netSalary;

    private BigDecimal presentDays;
    private BigDecimal absentDays;
    private BigDecimal paidLeaveDays;
    private BigDecimal unpaidLeaveDays;
    private BigDecimal payableDays;
    private BigDecimal lopDays;
    private List<PayrollItemDataResponseDTO> payrollItems;
    private BigDecimal lopDeduction;
    private BigDecimal overtimeHours;
    private BigDecimal overtimeAmount;
}
package com.hrms.hrms_backend.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceSummaryResponseDTO {

    private UUID employeeId;

    private String employeeName;

    private String employeeCode;

    private long totalPresentDays;

    private long totalAbsentDays;

    private long totalHalfDays;

    private long totalLateMarks;

    private long totalEarlyLogouts;

    private BigDecimal totalWorkingHours;

    private BigDecimal totalOvertimeHours;

    private double attendancePercentage;

    private UUID createdBy;
    private UUID modifiedBy;
}
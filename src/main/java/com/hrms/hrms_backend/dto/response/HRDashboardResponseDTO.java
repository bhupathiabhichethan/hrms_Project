package com.hrms.hrms_backend.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HRDashboardResponseDTO {


    private LocalDate date;

    private Integer totalEmployees;

    private Integer activeEmployees;

    private Integer presentToday;

    private Integer absentToday;

    private Integer onLeaveToday;

    private Integer pendingLeaveRequests;

    private Integer pendingRegularizations;

    private Integer pendingProfileUpdates;

    private Integer payrollProcessedCount;

    private Integer pendingDocumentVerifications;

    private BigDecimal totalNetPayroll;
}
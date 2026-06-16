package com.hrms.hrms_backend.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminDashboardResponseDTO {

    private Long totalEmployees;

    private Long activeEmployees;

    private Long totalUsers;

    private Long activeUsers;

    private Long totalManagers;

    private Long totalHRs;

    private Integer pendingProfileUpdates;

    private Integer pendingDocumentVerifications;

    private Integer pendingRegularizations;

    private Long totalPayrollProcessed;
}
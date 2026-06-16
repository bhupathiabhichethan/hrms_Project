package com.hrms.hrms_backend.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeparationDashboardResponseDTO {

    private Long totalRequests;

    private Long requestedCount;

    private Long managerApprovedCount;

    private Long hrApprovedCount;

    private Long rejectedCount;

    private Long exitCompletedCount;
}
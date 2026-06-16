package com.hrms.hrms_backend.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveAnalyticsResponseDTO {

    private long totalLeaves;

    private long approvedLeaves;

    private long rejectedLeaves;

    private long cancelledLeaves;

    private long pendingLeaves;
}
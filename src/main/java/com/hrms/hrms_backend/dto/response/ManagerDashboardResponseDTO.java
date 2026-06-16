package com.hrms.hrms_backend.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ManagerDashboardResponseDTO {

    private Integer totalTeamMembers;

    private Integer pendingLeaveRequests;

    private Integer todayPresent;

    private Integer todayAbsent;

    private Integer todayOnLeave;
}
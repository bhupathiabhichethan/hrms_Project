package com.hrms.hrms_backend.dto.response;

import lombok.*;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingDashboardResponseDTO {

    private Long totalOnboardings;

    private Long pendingOnboardings;

    private Long inProgressOnboardings;

    private Long completedOnboardings;

    private Long totalTasks;

    private Long pendingTasks;

    private Long completedTasks;

    private Long overdueTasks;
}
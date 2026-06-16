package com.hrms.hrms_backend.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationDashboardResponseDTO {

    private long totalNotifications;

    private long unreadNotifications;

    private long readNotifications;
}
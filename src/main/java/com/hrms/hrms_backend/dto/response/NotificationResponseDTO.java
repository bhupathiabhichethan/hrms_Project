package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.Notification;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private UUID employeeId;

    private String title;

    private String message;

    private Notification.NotificationStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;
}
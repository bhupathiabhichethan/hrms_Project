package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private UUID employeeId;

    private String title;

    private String message;

    private UUID createdBy;
}
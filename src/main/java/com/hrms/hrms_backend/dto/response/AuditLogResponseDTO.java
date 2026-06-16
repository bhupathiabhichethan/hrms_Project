package com.hrms.hrms_backend.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private UUID performerId;

    private String actionType;

    private String tableName;

    private UUID recordId;

    private Map<String, Object> oldValues;

    private Map<String, Object> newValues;

    private LocalDateTime createdAt;
}
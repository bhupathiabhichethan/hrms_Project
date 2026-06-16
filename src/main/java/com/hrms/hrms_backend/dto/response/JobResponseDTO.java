package com.hrms.hrms_backend.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private String jobTitle;

    private String jobCode;

    private String jobDescription;

    private String jobLevel;

    private LocalDateTime createdAt;

    private UUID createdBy;

    private LocalDateTime modifiedAt;

    private UUID modifiedBy;
}
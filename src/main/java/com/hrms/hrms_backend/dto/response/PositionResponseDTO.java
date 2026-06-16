package com.hrms.hrms_backend.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PositionResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private UUID departmentId;

    private String departmentName;

    private String departmentCode;

    private UUID jobId;

    private String jobTitle;

    private String jobCode;

    private String positionTitle;

    private String positionCode;

    private UUID reportsToPositionId;

    private String reportsToPositionTitle;

    private String reportsToPositionCode;

    private Integer headcount;

    private String description;

    private LocalDateTime createdAt;

    private UUID createdBy;

    private LocalDateTime modifiedAt;

    private UUID modifiedBy;
}
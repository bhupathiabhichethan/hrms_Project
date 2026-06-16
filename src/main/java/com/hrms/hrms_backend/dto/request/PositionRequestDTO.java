package com.hrms.hrms_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PositionRequestDTO {

    @NotNull(message = "Department ID is required")
    private UUID departmentId;

    @NotNull(message = "Job ID is required")
    private UUID jobId;

    @NotBlank(message = "Position title is required")
    private String positionTitle;

    @NotBlank(message = "Position code is required")
    private String positionCode;

    private UUID reportsToPositionId;

    private Integer headcount;

    private String description;
}
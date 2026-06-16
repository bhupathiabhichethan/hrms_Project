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
public class JobRequestDTO {

//    @NotNull(message = "Organization ID is required")
//    private UUID organizationId;
//
//    @NotNull(message = "Branch ID is required")
//    private UUID branchId;

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    @NotBlank(message = "Job code is required")
    private String jobCode;

    private String jobDescription;

    private String jobLevel;

//    private UUID createdBy;
}
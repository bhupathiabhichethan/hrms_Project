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
public class DepartmentRequestDTO {

//    @NotNull(message = "Organization ID is required")
//    private UUID organizationId;
//
//    @NotNull(message = "Branch ID is required")
//    private UUID branchId;

    private UUID parentDepartmentId;

    @NotBlank(message = "Department name is required")
    private String departmentName;

    @NotBlank(message = "Department code is required")
    private String departmentCode;

    private String description;

//    private UUID createdBy;
}
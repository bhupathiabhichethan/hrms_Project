package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.SalaryComponent;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalaryComponentRequestDTO {

    private UUID organizationId;
    private UUID branchId;
    private String componentName;
    private SalaryComponent.SalaryComponentType componentType;
    private Boolean isTaxable;
    private Boolean isStatutory;
    private UUID createdBy;
}
package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.SalaryComponent;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalaryComponentResponseDTO {

    private UUID referenceId;
    private UUID organizationId;
    private UUID branchId;
    private String componentName;
    private SalaryComponent.SalaryComponentType componentType;
    private Boolean isTaxable;
    private Boolean isStatutory;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
    private UUID createdBy;
    private UUID modifiedBy;
}
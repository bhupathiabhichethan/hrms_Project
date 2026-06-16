package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.DevelopmentPlan;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DevelopmentPlanResponseDTO {

    private UUID referenceId;

    private UUID organizationId;
    private UUID branchId;

    private UUID employeeId;
    private String employeeName;

    private String planTitle;
    private String planDescription;

    private LocalDate targetCompletionDate;

    private DevelopmentPlan.PlanStatus planStatus;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    private UUID createdBy;

    private UUID modifiedBy;
}
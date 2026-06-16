package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.DevelopmentPlan;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DevelopmentPlanRequestDTO {

    private UUID organizationId;
    private UUID branchId;

    private UUID employeeId;

    private String planTitle;
    private String planDescription;

    private LocalDate targetCompletionDate;

    private DevelopmentPlan.PlanStatus planStatus;

//    private UUID createdBy;
}
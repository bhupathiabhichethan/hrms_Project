package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeekendPolicyRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private String policyName;

    private Boolean mondayOff;

    private Boolean tuesdayOff;

    private Boolean wednesdayOff;

    private Boolean thursdayOff;

    private Boolean fridayOff;

    private Boolean saturdayOff;

    private Boolean sundayOff;

    private Boolean active;

    private UUID createdBy;
}
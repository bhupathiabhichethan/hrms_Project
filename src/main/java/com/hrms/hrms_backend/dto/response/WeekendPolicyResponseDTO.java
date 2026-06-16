package com.hrms.hrms_backend.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeekendPolicyResponseDTO {

    private UUID referenceId;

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

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;
}
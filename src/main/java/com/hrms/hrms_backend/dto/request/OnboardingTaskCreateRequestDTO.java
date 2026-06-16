package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingTaskCreateRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private UUID onboardingId;

    private String taskName;

    private String description;

    private UUID assignedToEmployeeId;

    private LocalDate dueDate;

    private String status;
}
package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingCreateRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private UUID applicationId;

//    private UUID employeeId;

    private LocalDate joiningDate;

    private LocalDate orientationDate;

    private UUID buddyEmployeeId;

    private String status;
}
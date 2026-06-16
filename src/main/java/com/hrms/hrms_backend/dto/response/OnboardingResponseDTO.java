package com.hrms.hrms_backend.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private UUID applicationId;

    private UUID employeeId;

    private String employeeName;

    private LocalDate joiningDate;

    private LocalDate orientationDate;

    private UUID buddyEmployeeId;

    private String buddyEmployeeName;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private UUID createdBy;

    private UUID modifiedBy;
}
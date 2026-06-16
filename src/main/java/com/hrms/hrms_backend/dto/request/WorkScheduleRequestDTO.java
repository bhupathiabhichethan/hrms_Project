package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkScheduleRequestDTO {

    private UUID organizationId;
    private UUID branchId;
    private UUID employeeId;
    private UUID shiftId;
    private String weeklyOffDay;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
//    private UUID createdBy;
}
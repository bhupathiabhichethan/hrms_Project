package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveRequestApplyDTO {

    private UUID organizationId;
    private UUID branchId;
    private UUID employeeId;
    private UUID leaveTypeId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean halfDay;
    private String reason;
    private UUID createdBy;
}
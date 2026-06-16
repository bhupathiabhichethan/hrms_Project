package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceRegularizationRequestDTO {

    private UUID organizationId;
    private UUID branchId;
    private UUID employeeId;
    private UUID attendanceId;
    private LocalDateTime requestedClockIn;
    private LocalDateTime requestedClockOut;
    private String reason;
//    private UUID createdBy;
}
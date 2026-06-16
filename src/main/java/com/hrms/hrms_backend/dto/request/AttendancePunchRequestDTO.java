package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.Attendance;
import com.hrms.hrms_backend.entity.AttendanceRawLog;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendancePunchRequestDTO {

    private UUID organizationId;
    private UUID branchId;
    private UUID employeeId;
    private LocalDateTime logTime;
    private AttendanceRawLog.AttendanceDirectionType direction;
    private Attendance.AttendanceSourceType source;
    private String deviceId;
    private String gpsCoordinates;
//    private UUID createdBy;
}
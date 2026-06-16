package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.Attendance;
import com.hrms.hrms_backend.entity.AttendanceRawLog;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ESSAttendancePunchRequestDTO {

    private LocalDateTime logTime;

    private AttendanceRawLog.AttendanceDirectionType direction;

    private Attendance.AttendanceSourceType source;

    private String deviceId;

    private String gpsCoordinates;
}
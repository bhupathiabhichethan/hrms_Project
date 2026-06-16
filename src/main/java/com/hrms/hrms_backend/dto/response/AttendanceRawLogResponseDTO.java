package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.AttendanceRawLog;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceRawLogResponseDTO {

    private UUID referenceId;
    private UUID organizationId;
    private UUID branchId;

    private UUID employeeId;
    private String employeeName;

    private LocalDateTime logTime;
    private AttendanceRawLog.AttendanceDirectionType direction;

    private String deviceId;
    private String gpsCoordinates;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
    private UUID createdBy;
    private UUID modifiedBy;
}
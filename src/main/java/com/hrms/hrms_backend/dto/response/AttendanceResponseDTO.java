package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.Attendance;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceResponseDTO {

    private UUID referenceId;
    private UUID organizationId;
    private UUID branchId;

    private UUID employeeId;
    private String employeeName;
    private String employeeCode;

    private LocalDate attendanceDate;
    private LocalDateTime clockIn;
    private LocalDateTime clockOut;

    private Attendance.AttendanceSourceType source;
    private BigDecimal workingHours;
    private BigDecimal overtimeHours;
    private Attendance.AttendanceStatusType status;
    private Boolean regularized;

    private Boolean lateMark;

    private Boolean earlyLogout;

    private String remarks;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    private UUID createdBy;
    private UUID modifiedBy;
}
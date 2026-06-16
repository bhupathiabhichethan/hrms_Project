package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.AttendanceRegularization;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceRegularizationResponseDTO {

    private UUID referenceId;
    private UUID organizationId;
    private UUID branchId;

    private UUID employeeId;
    private String employeeName;

    private UUID attendanceId;

    private LocalDateTime requestedClockIn;
    private LocalDateTime requestedClockOut;

    private String reason;
    private AttendanceRegularization.ApprovalStatus status;

    private UUID reviewedBy;
    private String reviewerName;
    private String reviewerComments;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    private UUID createdBy;

    private UUID modifiedBy;
}
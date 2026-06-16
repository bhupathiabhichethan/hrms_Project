package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.LeaveRequest;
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
public class LeaveRequestResponseDTO {

    private UUID referenceId;
    private UUID organizationId;
    private UUID branchId;

    private UUID employeeId;
    private String employeeName;
    private String employeeCode;

    private UUID leaveTypeId;
    private String leaveName;
    private String leaveCode;

    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalDays;
    private String reason;

    private LeaveRequest.LeaveStatus status;
    private Boolean halfDay;

    private UUID reviewedBy;
    private String reviewerName;
    private String reviewerComments;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
}
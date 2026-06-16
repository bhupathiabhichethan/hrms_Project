package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.SeparationRequest;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeparationResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private UUID employeeId;

    private String employeeName;

    private String employeeCode;

    private SeparationRequest.SeparationType separationType;

    private LocalDate resignationDate;

    private LocalDate requestedLastWorkingDate;

    private LocalDate approvedLastWorkingDate;

    private String reason;

    private SeparationRequest.SeparationStatus status;

    private UUID managerId;

    private String managerComments;

    private LocalDateTime managerReviewedAt;

    private UUID hrId;

    private String hrComments;

    private LocalDateTime hrReviewedAt;

    private Boolean assetClearanceCompleted;

    private Boolean finalSettlementCompleted;

    private Boolean exitInterviewCompleted;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private UUID createdBy;

    private UUID modifiedBy;
}
package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.ProfileUpdateRequest;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileUpdateResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private UUID employeeId;

    private String employeeName;

    private String employeeCode;

    private Map<String, Object> requestedChanges;

    private ProfileUpdateRequest.ApprovalStatus status;

    private UUID reviewedBy;

    private String reviewerComments;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private UUID createdBy;
    private UUID modifiedBy;
}
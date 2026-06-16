package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.Application;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private UUID candidateId;

    private String candidateName;

    private UUID jobPostingId;

    private String jobPostingTitle;

    private Application.ApplicationStatus status;

    private LocalDate appliedDate;

    private String remarks;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private UUID createdBy;

    private UUID modifiedBy;
}
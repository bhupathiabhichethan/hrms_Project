package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationCreateRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private UUID candidateId;

    private UUID jobPostingId;

    private String remarks;

//    private UUID createdBy;
}
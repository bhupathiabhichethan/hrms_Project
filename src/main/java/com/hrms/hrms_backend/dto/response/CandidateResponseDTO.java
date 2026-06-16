package com.hrms.hrms_backend.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private String firstName;

    private String lastName;

    private String email;

    private String phone;

    private BigDecimal totalExperience;

    private String currentCompany;

    private String resumePath;

    private String source;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private UUID createdBy;

    private UUID modifiedBy;
}
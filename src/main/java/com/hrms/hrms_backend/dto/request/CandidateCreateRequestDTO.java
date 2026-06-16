package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateCreateRequestDTO {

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

//    private UUID createdBy;
}
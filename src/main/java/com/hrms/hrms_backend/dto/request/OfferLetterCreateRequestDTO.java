package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfferLetterCreateRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private UUID applicationId;

    private UUID offeredPositionId;

    private BigDecimal offeredSalary;

    private String filePath;

    private LocalDate issueDate;

    private LocalDate expiryDate;

    private String remarks;

//    private UUID createdBy;
}
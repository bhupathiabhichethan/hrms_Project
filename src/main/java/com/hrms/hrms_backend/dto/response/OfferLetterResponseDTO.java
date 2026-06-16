package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.OfferLetter;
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
public class OfferLetterResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private UUID applicationId;

    private UUID offeredPositionId;

    private String positionTitle;

    private BigDecimal offeredSalary;

    private String filePath;

    private LocalDate issueDate;

    private LocalDate expiryDate;

    private OfferLetter.OfferStatus status;

    private String remarks;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private UUID createdBy;

    private UUID modifiedBy;
}
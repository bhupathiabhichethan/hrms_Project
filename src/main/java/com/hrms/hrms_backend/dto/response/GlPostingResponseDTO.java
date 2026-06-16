package com.hrms.hrms_backend.dto.response;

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
public class GlPostingResponseDTO {

    private UUID referenceId;
    private UUID organizationId;
    private UUID branchId;

    private UUID payrollId;
    private LocalDate postingDate;
    private String accountCode;

    private BigDecimal debitAmount;
    private BigDecimal creditAmount;

    private String remarks;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    private UUID createdBy;
    private UUID modifiedBy;

//    private UUID createdBy;
//    private UUID modifiedBy;
}
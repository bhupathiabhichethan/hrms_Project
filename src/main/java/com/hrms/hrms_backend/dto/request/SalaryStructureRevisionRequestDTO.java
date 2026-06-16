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
public class SalaryStructureRevisionRequestDTO {

    private UUID organizationId;
    private UUID branchId;
    private UUID employeeId;
    private UUID componentId;
    private BigDecimal newAmount;
    private LocalDate effectiveFrom;
    private UUID createdBy;
}
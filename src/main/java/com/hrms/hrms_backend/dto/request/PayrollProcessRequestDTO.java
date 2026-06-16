package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollProcessRequestDTO {

    private UUID organizationId;
    private UUID branchId;
    private UUID employeeId;
    private UUID payCycleId;
    private LocalDate payPeriodStart;
    private LocalDate payPeriodEnd;
    private Boolean isOffCycle;
    private String offCycleReason;
    private UUID createdBy;
}
package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkPayslipGenerateRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private LocalDate payPeriodStart;

    private LocalDate payPeriodEnd;
}
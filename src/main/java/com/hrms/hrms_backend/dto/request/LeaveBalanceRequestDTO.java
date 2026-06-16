package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveBalanceRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private UUID employeeId;

    private UUID leaveTypeId;

    private Integer leaveYear;

    private BigDecimal openingBalance;

    private BigDecimal creditedLeaves;

    private BigDecimal carryForwardedLeaves;

    private BigDecimal encashableLeaves;

    private UUID createdBy;
}
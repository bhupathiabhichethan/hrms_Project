package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveTypeRequestDTO {

    private UUID organizationId;
    private UUID branchId;
    private String leaveName;
    private String leaveCode;
    private BigDecimal daysAllowed;
    private Boolean carryForwardAllowed;
    private Boolean paidLeave;
    private BigDecimal monthlyCredit;
    private BigDecimal yearlyCredit;
    private Boolean autoCreditEnabled;
    private Boolean encashmentAllowed;
    private BigDecimal maxCarryForwardDays;
    private UUID createdBy;
}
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
public class LeaveTypeResponseDTO {

    private UUID referenceId;
    private UUID organizationId;
    private UUID branchId;
    private String leaveName;
    private String leaveCode;
    private BigDecimal daysAllowed;
    private Boolean carryForwardAllowed;
    private Boolean encashmentAllowed;
    private BigDecimal maxCarryForwardDays;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
    private Boolean paidLeave;

    private BigDecimal monthlyCredit;

    private BigDecimal yearlyCredit;

    private Boolean autoCreditEnabled;
}
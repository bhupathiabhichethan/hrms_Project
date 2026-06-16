package com.hrms.hrms_backend.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveBalanceResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private UUID employeeId;

    private String employeeName;

    private String employeeCode;

    private UUID leaveTypeId;

    private String leaveTypeName;

    private String leaveTypeCode;

    private Integer leaveYear;

    private BigDecimal openingBalance;

    private BigDecimal creditedLeaves;

    private BigDecimal usedLeaves;

    private BigDecimal remainingLeaves;

    private BigDecimal carryForwardedLeaves;

    private BigDecimal encashableLeaves;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;
}
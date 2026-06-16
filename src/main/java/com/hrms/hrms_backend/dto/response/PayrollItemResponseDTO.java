package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.PayrollItem;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollItemResponseDTO {

    private UUID referenceId;

    private UUID payrollId;

    private String componentName;

    private PayrollItem.PayrollItemType itemType;

    private BigDecimal amount;

    private String remarks;

    private UUID createdBy;
    private UUID modifiedBy;
}
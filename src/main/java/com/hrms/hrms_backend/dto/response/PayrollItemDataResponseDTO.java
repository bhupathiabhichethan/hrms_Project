package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.PayrollItem;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollItemDataResponseDTO {

    private String componentName;

    private PayrollItem.PayrollItemType itemType;

    private BigDecimal amount;

    private String remarks;
}
//should return:
//totals
//payroll breakdown rows
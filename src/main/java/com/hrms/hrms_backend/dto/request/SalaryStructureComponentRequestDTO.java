package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalaryStructureComponentRequestDTO {

    private UUID componentId;

    private BigDecimal amount;
}
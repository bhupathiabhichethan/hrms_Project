package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoalProgressUpdateRequestDTO {

    private BigDecimal achievedValue;

//    private UUID modifiedBy;
}
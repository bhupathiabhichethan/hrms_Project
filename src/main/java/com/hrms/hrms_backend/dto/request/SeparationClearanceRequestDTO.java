package com.hrms.hrms_backend.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeparationClearanceRequestDTO {

    private Boolean assetClearanceCompleted;

    private Boolean finalSettlementCompleted;

    private Boolean exitInterviewCompleted;
}
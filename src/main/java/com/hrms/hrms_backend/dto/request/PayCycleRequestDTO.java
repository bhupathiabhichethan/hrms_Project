package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayCycleRequestDTO {

    private UUID organizationId;
    private UUID branchId;
    private String cycleName;
    private Integer startDay;
    private Integer endDay;
    private Integer payDay;
    private UUID createdBy;
}
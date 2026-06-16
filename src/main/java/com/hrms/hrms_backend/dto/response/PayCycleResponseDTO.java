package com.hrms.hrms_backend.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayCycleResponseDTO {

    private UUID referenceId;
    private UUID organizationId;
    private UUID branchId;

    private String cycleName;
    private Integer startDay;
    private Integer endDay;
    private Integer payDay;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    private UUID createdBy;
    private UUID modifiedBy;
}
package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetReturnRequestCreateDTO {

    private UUID organizationId;

    private UUID branchId;

    private UUID assetId;

    private UUID assignmentId;

    private UUID employeeId;

    private String reason;

    private LocalDate requestedReturnDate;

//    private UUID createdBy;
}
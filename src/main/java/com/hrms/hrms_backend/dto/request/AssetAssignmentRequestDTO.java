package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.Asset;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetAssignmentRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private UUID assetId;

    private UUID employeeId;

    private LocalDate assignedDate;

    private LocalDate expectedReturnDate;

    private Asset.AssetCondition assignedCondition;

    private String remarks;

//    private UUID createdBy;
}
package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.Asset;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetAssignmentResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private UUID assetId;

    private String assetCode;

    private String assetName;

    private String assetType;

    private UUID employeeId;

    private String employeeName;

    private String employeeCode;

    private LocalDate assignedDate;

    private LocalDate expectedReturnDate;

    private LocalDate actualReturnDate;

    private Asset.AssetCondition assignedCondition;

    private Asset.AssetCondition returnedCondition;

    private Asset.AssetStatus status;

    private String remarks;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private UUID createdBy;
    private UUID modifiedBy;
}
package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.Asset;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private String assetCode;

    private String assetName;

    private String assetType;

    private String serialNumber;

    private LocalDate purchaseDate;

    private BigDecimal purchaseCost;

    private Asset.AssetStatus status;

    private Asset.AssetCondition condition;

    private String remarks;

//    private UUID createdBy;
}
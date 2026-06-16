package com.hrms.hrms_backend.dto.response;


import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetDashboardResponseDTO {

    private Long totalAssets;

    private Long availableAssets;

    private Long assignedAssets;

    private Long returnedAssets;

    private Long damagedAssets;

    private Long lostAssets;

    private Long retiredAssets;

    private Long assetsAssignedToday;

    private Long assetsReturnedToday;

    private BigDecimal totalAssetValue;
}
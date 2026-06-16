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
public class AssetReturnRequestDTO {

    private LocalDate actualReturnDate;

    private Asset.AssetCondition returnedCondition;

    private String remarks;

//    private UUID modifiedBy;
}
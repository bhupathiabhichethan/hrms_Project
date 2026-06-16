package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetReturnRequestApprovalDTO {

    private String hrRemarks;

//    private UUID modifiedBy;
}
package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.AssetReturnRequest;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetReturnRequestResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private UUID assetId;

    private String assetCode;

    private String assetName;

    private UUID assignmentId;

    private UUID employeeId;

    private String employeeName;

    private String employeeCode;

    private String reason;

    private LocalDate requestedReturnDate;

    private AssetReturnRequest.ReturnRequestStatus status;

    private String hrRemarks;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private UUID createdBy;
    private UUID modifiedBy;
}
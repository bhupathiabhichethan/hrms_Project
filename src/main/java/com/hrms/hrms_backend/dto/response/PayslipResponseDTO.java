package com.hrms.hrms_backend.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayslipResponseDTO {

    private UUID referenceId;
    private UUID organizationId;
    private UUID branchId;

    private UUID payrollId;
    private String filePath;
    private LocalDateTime generatedAt;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
    private UUID createdBy;
    private UUID modifiedBy;
}
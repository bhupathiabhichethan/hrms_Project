package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.ReviewCycle;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewCycleResponseDTO {

    private UUID referenceId;

    private UUID organizationId;
    private UUID branchId;

    private String cycleName;

    private LocalDate startDate;
    private LocalDate endDate;

    private ReviewCycle.ReviewCycleStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    private UUID createdBy;

    private UUID modifiedBy;
}
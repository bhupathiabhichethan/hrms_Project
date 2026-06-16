package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.ReviewCycle;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewCycleRequestDTO {

    private UUID organizationId;
    private UUID branchId;

    private String cycleName;

    private LocalDate startDate;
    private LocalDate endDate;

    private ReviewCycle.ReviewCycleStatus status;

//    private UUID createdBy;
}
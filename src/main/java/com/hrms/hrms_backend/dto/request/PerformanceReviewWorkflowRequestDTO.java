package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceReviewWorkflowRequestDTO {

    private Double selfRating;

    private Double managerRating;

    private String reviewComments;

//    private UUID modifiedBy;
}
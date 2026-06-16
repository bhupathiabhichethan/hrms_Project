package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewFeedbackRequestDTO {

    private String feedback;

    private BigDecimal rating;

//    private UUID modifiedBy;
}
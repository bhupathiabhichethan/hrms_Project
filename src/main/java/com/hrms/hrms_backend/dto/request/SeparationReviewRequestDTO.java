package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeparationReviewRequestDTO {

    private LocalDate approvedLastWorkingDate;

    private String comments;
}
package com.hrms.hrms_backend.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingStatusUpdateRequestDTO {

    private String status;
}
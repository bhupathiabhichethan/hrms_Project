package com.hrms.hrms_backend.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingTaskStatusUpdateRequestDTO {

    private String status;
}
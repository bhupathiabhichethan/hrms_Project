package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.SeparationRequest;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeparationRequestDTO {

    private SeparationRequest.SeparationType separationType;

    private LocalDate resignationDate;

    private LocalDate requestedLastWorkingDate;

    private String reason;
}
package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ESSLeaveApplyRequestDTO {

    private UUID leaveTypeId;

    private LocalDate startDate;

    private LocalDate endDate;

    private String reason;
}
package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceAutoProcessRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private LocalDate attendanceDate;

//    private UUID createdBy;
}
package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.Shift;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShiftRequestDTO {

    private UUID organizationId;
    private UUID branchId;
    private String shiftName;
    private Shift.ShiftType shiftType;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer breakMinutes;
    private Integer lateGraceMinutes;
    private BigDecimal minimumPresentHours;
    private BigDecimal minimumHalfDayHours;
//    private UUID createdBy;
}
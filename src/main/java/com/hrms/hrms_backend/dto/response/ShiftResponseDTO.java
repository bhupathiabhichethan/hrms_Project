package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.Shift;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShiftResponseDTO {

    private UUID referenceId;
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
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
    private UUID createdBy;
    private UUID modifiedBy;
}
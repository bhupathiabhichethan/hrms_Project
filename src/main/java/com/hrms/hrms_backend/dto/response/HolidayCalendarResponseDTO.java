package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.HolidayCalendar;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HolidayCalendarResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private String holidayName;

    private LocalDate holidayDate;

    private HolidayCalendar.HolidayType holidayType;

    private Boolean isOptional;

    private String description;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private UUID createdBy;

    private UUID modifiedBy;
}
package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.HolidayCalendar;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HolidayCalendarRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private String holidayName;

    private LocalDate holidayDate;

    private HolidayCalendar.HolidayType holidayType;

    private Boolean isOptional;

    private String description;

//    private UUID createdBy;
}
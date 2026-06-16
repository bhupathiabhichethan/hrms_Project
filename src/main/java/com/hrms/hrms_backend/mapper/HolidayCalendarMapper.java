package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.HolidayCalendarRequestDTO;
import com.hrms.hrms_backend.dto.response.HolidayCalendarResponseDTO;
import com.hrms.hrms_backend.entity.HolidayCalendar;

import java.time.LocalDateTime;

public class HolidayCalendarMapper {

    public static HolidayCalendar toHolidayCalendarEntity(
            HolidayCalendarRequestDTO requestDTO
    ) {

        return HolidayCalendar.builder()
                .organizationId(requestDTO.getOrganizationId())
                .branchId(requestDTO.getBranchId())
                .holidayName(requestDTO.getHolidayName())
                .holidayDate(requestDTO.getHolidayDate())
                .holidayType(requestDTO.getHolidayType())
                .isOptional(requestDTO.getIsOptional())
                .description(requestDTO.getDescription())
                .createdAt(LocalDateTime.now())
//                .createdBy(requestDTO.getCreatedBy())
                .build();
    }

    public static HolidayCalendarResponseDTO toHolidayCalendarResponse(
            HolidayCalendar holidayCalendar
    ) {

        return HolidayCalendarResponseDTO.builder()
                .referenceId(holidayCalendar.getReferenceId())
                .organizationId(holidayCalendar.getOrganizationId())
                .branchId(holidayCalendar.getBranchId())
                .holidayName(holidayCalendar.getHolidayName())
                .holidayDate(holidayCalendar.getHolidayDate())
                .holidayType(holidayCalendar.getHolidayType())
                .isOptional(holidayCalendar.getIsOptional())
                .description(holidayCalendar.getDescription())
                .createdAt(holidayCalendar.getCreatedAt())
                .modifiedAt(holidayCalendar.getModifiedAt())
                .createdBy(holidayCalendar.getCreatedBy())
                .modifiedBy(holidayCalendar.getModifiedBy())
                .build();
    }
}
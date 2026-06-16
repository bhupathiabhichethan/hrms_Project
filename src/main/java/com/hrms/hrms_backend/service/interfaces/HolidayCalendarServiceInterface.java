package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.HolidayCalendarRequestDTO;
import com.hrms.hrms_backend.dto.response.HolidayCalendarResponseDTO;

import java.util.List;
import java.util.UUID;

public interface HolidayCalendarServiceInterface {

    List<HolidayCalendarResponseDTO> createHolidays(
            List<HolidayCalendarRequestDTO> requestDTOs
    );

    List<HolidayCalendarResponseDTO> getHolidays(
            UUID organizationId,
            UUID branchId
    );
}
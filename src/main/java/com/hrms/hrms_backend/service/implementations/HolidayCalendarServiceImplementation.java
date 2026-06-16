package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.HolidayCalendarRequestDTO;
import com.hrms.hrms_backend.dto.response.HolidayCalendarResponseDTO;
import com.hrms.hrms_backend.entity.HolidayCalendar;
import com.hrms.hrms_backend.exception.DuplicateResourceException;
import com.hrms.hrms_backend.mapper.HolidayCalendarMapper;
import com.hrms.hrms_backend.repository.HolidayCalendarRepository;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;
import com.hrms.hrms_backend.service.interfaces.HolidayCalendarServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HolidayCalendarServiceImplementation
        implements HolidayCalendarServiceInterface {

    private final HolidayCalendarRepository holidayCalendarRepository;
    private final CurrentUserServiceInterface currentUserServiceInterface;

    @Override
    public List<HolidayCalendarResponseDTO> createHolidays(
            List<HolidayCalendarRequestDTO> requestDTOs
    ) {

        List<HolidayCalendar> holidays = requestDTOs.stream()
                .map(requestDTO -> {

                    boolean exists = holidayCalendarRepository
                            .existsByBranchIdAndHolidayDateAndDeletedAtIsNull(
                                    requestDTO.getBranchId(),
                                    requestDTO.getHolidayDate()
                            );

                    if (exists) {
                        throw new DuplicateResourceException(
                                "Holiday already exists for this date: "
                                        + requestDTO.getHolidayDate()
                        );
                    }

                    HolidayCalendar holiday =
                            HolidayCalendarMapper.toHolidayCalendarEntity(requestDTO);

                    holiday.setCreatedBy(
                            currentUserServiceInterface.getCurrentUserId()
                    );

                    return holiday;
                })
                .toList();

        return holidayCalendarRepository.saveAll(holidays)
                .stream()
                .map(HolidayCalendarMapper::toHolidayCalendarResponse)
                .toList();
    }

    @Override
    public List<HolidayCalendarResponseDTO> getHolidays(
            UUID organizationId,
            UUID branchId
    ) {

        return holidayCalendarRepository
                .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .map(HolidayCalendarMapper::toHolidayCalendarResponse)
                .toList();
    }
}
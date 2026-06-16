package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.HolidayCalendarRequestDTO;
import com.hrms.hrms_backend.dto.response.HolidayCalendarResponseDTO;
import com.hrms.hrms_backend.service.interfaces.HolidayCalendarServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/holidays")
@RequiredArgsConstructor
public class HolidayCalendarController {

    private final HolidayCalendarServiceInterface holidayCalendarService;

    @PostMapping
    public ResponseEntity<List<HolidayCalendarResponseDTO>> createHolidays(
            @RequestBody List<HolidayCalendarRequestDTO> requestDTOs
    ) {

        return ResponseEntity.ok(
                holidayCalendarService.createHolidays(requestDTOs)
        );
    }

    @GetMapping
    public ResponseEntity<List<HolidayCalendarResponseDTO>> getHolidays(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {

        return ResponseEntity.ok(
                holidayCalendarService.getHolidays(
                        organizationId,
                        branchId
                )
        );
    }
}
package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.entity.Attendance;
import com.hrms.hrms_backend.entity.AttendanceRegularization;
import com.hrms.hrms_backend.service.interfaces.AttendanceServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.time.LocalDate;
import com.hrms.hrms_backend.dto.response.AttendanceSummaryResponseDTO;


@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('HR','ADMIN','MANAGER')")
public class AttendanceController {

    private final AttendanceServiceInterface attendanceServiceInterface;

    @PostMapping("/shifts")
    public List<ShiftResponseDTO> createShifts(
            @RequestBody List<ShiftRequestDTO> requestDTOs
    ) {
        return attendanceServiceInterface.createShifts(requestDTOs);
    }

    @PostMapping("/auto-process")
    public ResponseEntity<String> autoProcessAttendance(
            @RequestBody AttendanceAutoProcessRequestDTO requestDTO
    ) {

        attendanceServiceInterface.autoProcessAttendance(requestDTO);

        return ResponseEntity.ok(
                "Attendance auto processing completed successfully"
        );
    }

    @GetMapping("/shifts")
    public List<ShiftResponseDTO> getShifts(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return attendanceServiceInterface.getShifts(organizationId, branchId);
    }

    @PostMapping("/work-schedules")
    public List<WorkScheduleResponseDTO> assignWorkSchedules(
            @RequestBody List<WorkScheduleRequestDTO> requestDTOs
    ) {
        return attendanceServiceInterface.assignWorkSchedules(requestDTOs);
    }

    @GetMapping("/work-schedules/employee/{employeeId}")
    public List<WorkScheduleResponseDTO> getEmployeeWorkSchedules(
            @PathVariable UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return attendanceServiceInterface.getEmployeeWorkSchedules(
                employeeId,
                organizationId,
                branchId
        );
    }

    @PostMapping("/punch")
    public List<AttendanceResponseDTO> punchAttendance(
            @RequestBody List<AttendancePunchRequestDTO> requestDTOs
    ) {
        return attendanceServiceInterface.punchAttendance(requestDTOs);
    }

    @GetMapping("/employee/{employeeId}")
    public List<AttendanceResponseDTO> getEmployeeAttendance(
            @PathVariable UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return attendanceServiceInterface.getEmployeeAttendance(
                employeeId,
                organizationId,
                branchId
        );
    }


    @GetMapping("/raw-logs/employee/{employeeId}")
    public List<AttendanceRawLogResponseDTO> getEmployeeRawLogs(

            @PathVariable UUID employeeId,

            @RequestParam UUID organizationId,

            @RequestParam UUID branchId
    ) {

        return attendanceServiceInterface.getEmployeeRawLogs(
                employeeId,
                organizationId,
                branchId
        );
    }

    @GetMapping("/raw-logs/date/{attendanceDate}")
    public List<AttendanceRawLogResponseDTO> getRawLogsByDate(

            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate attendanceDate,

            @RequestParam UUID organizationId,

            @RequestParam UUID branchId
    ) {

        return attendanceServiceInterface.getRawLogsByDate(
                organizationId,
                branchId,
                attendanceDate
        );
    }

    @GetMapping("/date/{attendanceDate}")
    public List<AttendanceResponseDTO> getAttendanceByDate(
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate attendanceDate,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return attendanceServiceInterface.getAttendanceByDate(
                organizationId,
                branchId,
                attendanceDate
        );
    }

    @PostMapping("/regularizations")
    public AttendanceRegularizationResponseDTO requestRegularization(
            @RequestBody AttendanceRegularizationRequestDTO requestDTO
    ) {
        return attendanceServiceInterface.requestRegularization(requestDTO);
    }

    @PutMapping("/regularizations/{regularizationId}/approve")
    public AttendanceRegularizationResponseDTO approveRegularization(
            @PathVariable UUID regularizationId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody AttendanceRegularizationReviewDTO requestDTO
    ) {
        return attendanceServiceInterface.approveRegularization(
                regularizationId,
                requestDTO,
                organizationId,
                branchId
        );
    }

    @PutMapping("/regularizations/{regularizationId}/reject")
    public AttendanceRegularizationResponseDTO rejectRegularization(
            @PathVariable UUID regularizationId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody AttendanceRegularizationReviewDTO requestDTO
    ) {
        return attendanceServiceInterface.rejectRegularization(
                regularizationId,
                requestDTO,
                organizationId,
                branchId
        );
    }

    @GetMapping("/regularizations")
    public List<AttendanceRegularizationResponseDTO> getRegularizations(

            @RequestParam UUID organizationId,

            @RequestParam UUID branchId,

            @RequestParam(required = false)
            AttendanceRegularization.ApprovalStatus status,

            @RequestParam(required = false)
            UUID employeeId
    ) {

        return attendanceServiceInterface.getRegularizations(
                organizationId,
                branchId,
                status,
                employeeId
        );
    }

    @GetMapping("/summary/{employeeId}")
    public AttendanceSummaryResponseDTO getAttendanceSummary(

            @PathVariable UUID employeeId,

            @RequestParam UUID organizationId,

            @RequestParam UUID branchId,

            @RequestParam LocalDate startDate,

            @RequestParam LocalDate endDate
    ) {

        return attendanceServiceInterface.getAttendanceSummary(
                employeeId,
                organizationId,
                branchId,
                startDate,
                endDate
        );
    }

    @GetMapping
    public Page<AttendanceResponseDTO> getAttendances(

            @RequestParam UUID organizationId,

            @RequestParam UUID branchId,

            @RequestParam(required = false)
            UUID employeeId,

            @RequestParam(required = false)
            Attendance.AttendanceStatusType status,

            @RequestParam(required = false)
            LocalDate startDate,

            @RequestParam(required = false)
            LocalDate endDate,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "attendanceDate")
            String sortBy,

            @RequestParam(defaultValue = "desc")
            String sortDir
    ) {

        return attendanceServiceInterface.getAttendances(
                organizationId,
                branchId,
                employeeId,
                status,
                startDate,
                endDate,
                page,
                size,
                sortBy,
                sortDir
        );
    }
}
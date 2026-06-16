package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.entity.Attendance;
import com.hrms.hrms_backend.entity.AttendanceRegularization;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AttendanceServiceInterface {

    List<ShiftResponseDTO> createShifts(
            List<ShiftRequestDTO> requestDTOs
    );

    List<ShiftResponseDTO> getShifts(
            UUID organizationId,
            UUID branchId
    );

    List<WorkScheduleResponseDTO> assignWorkSchedules(
            List<WorkScheduleRequestDTO> requestDTOs
    );

    List<WorkScheduleResponseDTO> getEmployeeWorkSchedules(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<AttendanceResponseDTO> punchAttendance(
            List<AttendancePunchRequestDTO> requestDTOs
    );

    List<AttendanceResponseDTO> getEmployeeAttendance(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<AttendanceResponseDTO> getAttendanceByDate(
            UUID organizationId,
            UUID branchId,
            LocalDate attendanceDate
    );

    AttendanceRegularizationResponseDTO requestRegularization(
            AttendanceRegularizationRequestDTO requestDTO
    );

    AttendanceRegularizationResponseDTO approveRegularization(
            UUID regularizationId,
            AttendanceRegularizationReviewDTO requestDTO,
            UUID organizationId,
            UUID branchId
    );

    AttendanceRegularizationResponseDTO rejectRegularization(
            UUID regularizationId,
            AttendanceRegularizationReviewDTO requestDTO,
            UUID organizationId,
            UUID branchId
    );

    List<AttendanceRegularizationResponseDTO>
    getRegularizations(

            UUID organizationId,

            UUID branchId,

            AttendanceRegularization.ApprovalStatus status,

            UUID employeeId
    );

    void autoProcessAttendance(
            AttendanceAutoProcessRequestDTO requestDTO
    );


    AttendanceSummaryResponseDTO getAttendanceSummary(
            UUID employeeId,
            UUID organizationId,
            UUID branchId,
            LocalDate startDate,
            LocalDate endDate
    );

    Page<AttendanceResponseDTO> getAttendances(

            UUID organizationId,

            UUID branchId,

            UUID employeeId,

            Attendance.AttendanceStatusType status,

            LocalDate startDate,

            LocalDate endDate,

            int page,

            int size,

            String sortBy,

            String sortDir
    );
    List<AttendanceRawLogResponseDTO> getEmployeeRawLogs(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<AttendanceRawLogResponseDTO> getRawLogsByDate(
            UUID organizationId,
            UUID branchId,
            LocalDate attendanceDate
    );
}
package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.entity.*;

import java.time.LocalDateTime;

public class AttendanceMapper {

    private AttendanceMapper() {
    }

    public static Shift toShiftEntity(ShiftRequestDTO dto) {
        return Shift.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .shiftName(dto.getShiftName())
                .shiftType(dto.getShiftType())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .breakMinutes(dto.getBreakMinutes())

                .lateGraceMinutes(dto.getLateGraceMinutes())
                .minimumPresentHours(dto.getMinimumPresentHours())
                .minimumHalfDayHours(dto.getMinimumHalfDayHours())

                .createdAt(LocalDateTime.now())
//            .createdBy(dto.getCreatedBy())
                .build();
    }

    public static ShiftResponseDTO toShiftResponse(Shift shift) {
        return ShiftResponseDTO.builder()
                .referenceId(shift.getReferenceId())
                .organizationId(shift.getOrganizationId())
                .branchId(shift.getBranchId())
                .shiftName(shift.getShiftName())
                .shiftType(shift.getShiftType())
                .startTime(shift.getStartTime())
                .endTime(shift.getEndTime())
                .breakMinutes(shift.getBreakMinutes())
                .lateGraceMinutes(shift.getLateGraceMinutes())
                .minimumPresentHours(shift.getMinimumPresentHours())
                .minimumHalfDayHours(shift.getMinimumHalfDayHours())
                .createdAt(shift.getCreatedAt())
                .createdBy(shift.getCreatedBy())
                .modifiedAt(shift.getModifiedAt())
                .modifiedBy(shift.getModifiedBy())
                .build();
    }

    public static WorkSchedule toWorkScheduleEntity(WorkScheduleRequestDTO dto) {
        return WorkSchedule.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .employeeId(dto.getEmployeeId())
                .shiftId(dto.getShiftId())
                .weeklyOffDay(dto.getWeeklyOffDay())
                .effectiveFrom(dto.getEffectiveFrom())
                .effectiveTo(dto.getEffectiveTo())
                .createdAt(LocalDateTime.now())
//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static WorkScheduleResponseDTO toWorkScheduleResponse(
            WorkSchedule workSchedule,
            Employee employee,
            Shift shift
    ) {
        return WorkScheduleResponseDTO.builder()
                .referenceId(workSchedule.getReferenceId())
                .organizationId(workSchedule.getOrganizationId())
                .branchId(workSchedule.getBranchId())
                .employeeId(workSchedule.getEmployeeId())
                .employeeName(employee != null ? getFullName(employee) : null)
                .shiftId(workSchedule.getShiftId())
                .shiftName(shift != null ? shift.getShiftName() : null)
                .weeklyOffDay(workSchedule.getWeeklyOffDay())
                .effectiveFrom(workSchedule.getEffectiveFrom())
                .effectiveTo(workSchedule.getEffectiveTo())
                .createdAt(workSchedule.getCreatedAt())
                .createdBy(workSchedule.getCreatedBy())
                .modifiedAt(workSchedule.getModifiedAt())
                .modifiedBy(workSchedule.getModifiedBy())
                .build();
    }

    public static AttendanceRawLog toAttendanceRawLogEntity(
            AttendancePunchRequestDTO dto
    ) {
        return AttendanceRawLog.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .employeeId(dto.getEmployeeId())
                .logTime(dto.getLogTime())
                .direction(dto.getDirection())
                .deviceId(dto.getDeviceId())
                .gpsCoordinates(dto.getGpsCoordinates())
                .createdAt(LocalDateTime.now())
//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static AttendanceRawLogResponseDTO toAttendanceRawLogResponse(
            AttendanceRawLog rawLog,
            Employee employee
    ) {
        return AttendanceRawLogResponseDTO.builder()
                .referenceId(rawLog.getReferenceId())
                .organizationId(rawLog.getOrganizationId())
                .branchId(rawLog.getBranchId())
                .employeeId(rawLog.getEmployeeId())
                .employeeName(employee != null ? getFullName(employee) : null)
                .logTime(rawLog.getLogTime())
                .direction(rawLog.getDirection())
                .deviceId(rawLog.getDeviceId())
                .gpsCoordinates(rawLog.getGpsCoordinates())
                .createdAt(rawLog.getCreatedAt())
                .createdBy(rawLog.getCreatedBy())
                .modifiedAt(rawLog.getModifiedAt())
                .modifiedBy(rawLog.getModifiedBy())
                .build();
    }
    public static AttendanceResponseDTO toAttendanceResponse(
            Attendance attendance,
            Employee employee
    ) {
        return AttendanceResponseDTO.builder()
                .referenceId(attendance.getReferenceId())
                .organizationId(attendance.getOrganizationId())
                .branchId(attendance.getBranchId())
                .employeeId(attendance.getEmployeeId())
                .employeeName(employee != null ? getFullName(employee) : null)
                .employeeCode(employee != null ? employee.getEmployeeCode() : null)
                .attendanceDate(attendance.getAttendanceDate())
                .clockIn(attendance.getClockIn())
                .clockOut(attendance.getClockOut())
                .source(attendance.getSource())
                .workingHours(attendance.getWorkingHours())
                .overtimeHours(attendance.getOvertimeHours())
                .status(attendance.getStatus())
                .regularized(attendance.getRegularized())
                .lateMark(attendance.getLateMark())
                .earlyLogout(attendance.getEarlyLogout())
                .remarks(attendance.getRemarks())
                .createdAt(attendance.getCreatedAt())
                .createdBy(attendance.getCreatedBy())
                .modifiedAt(attendance.getModifiedAt())
                .modifiedBy(attendance.getModifiedBy())
                .build();
    }

    public static AttendanceRegularization toRegularizationEntity(
            AttendanceRegularizationRequestDTO dto
    ) {
        return AttendanceRegularization.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .employeeId(dto.getEmployeeId())
                .attendanceId(dto.getAttendanceId())
                .requestedClockIn(dto.getRequestedClockIn())
                .requestedClockOut(dto.getRequestedClockOut())
                .reason(dto.getReason())
                .status(AttendanceRegularization.ApprovalStatus.PENDING)
                .createdAt(LocalDateTime.now())
//                .createdBy(dto.getCreatedBy())
                .build();
    }
    public static AttendanceRegularizationResponseDTO toRegularizationResponse(
            AttendanceRegularization regularization,
            Employee employee,
            Employee reviewer
    ) {
        return AttendanceRegularizationResponseDTO.builder()
                .referenceId(regularization.getReferenceId())
                .organizationId(regularization.getOrganizationId())
                .branchId(regularization.getBranchId())
                .employeeId(regularization.getEmployeeId())
                .employeeName(employee != null ? getFullName(employee) : null)
                .attendanceId(regularization.getAttendanceId())
                .requestedClockIn(regularization.getRequestedClockIn())
                .requestedClockOut(regularization.getRequestedClockOut())
                .reason(regularization.getReason())
                .status(regularization.getStatus())
                .reviewedBy(regularization.getReviewedBy())
                .reviewerName(reviewer != null ? getFullName(reviewer) : null)
                .reviewerComments(regularization.getReviewerComments())
                .createdAt(regularization.getCreatedAt())
                .createdBy(regularization.getCreatedBy())
                .modifiedAt(regularization.getModifiedAt())
                .modifiedBy(regularization.getModifiedBy())
                .build();
    }
    private static String getFullName(Employee employee) {
        return employee.getLastName() == null
                ? employee.getFirstName()
                : employee.getFirstName() + " " + employee.getLastName();
    }
}
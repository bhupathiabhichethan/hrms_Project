package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.entity.*;
import com.hrms.hrms_backend.exception.DuplicateResourceException;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.AttendanceMapper;
import com.hrms.hrms_backend.repository.*;
import com.hrms.hrms_backend.service.interfaces.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImplementation implements AttendanceServiceInterface {

    private final ShiftRepository shiftRepository;
    private final WorkScheduleRepository workScheduleRepository;
    private final AttendanceRawLogRepository attendanceRawLogRepository;
    private final AttendanceRepository attendanceRepository;
    private final AttendanceRegularizationRepository attendanceRegularizationRepository;
    private final EmployeeRepository employeeRepository;
    private final HolidayCalendarRepository holidayCalendarRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final WeekendPolicyRepository weekendPolicyRepository;
    private final NotificationServiceInterface notificationServiceInterface;
    private final EmailServiceInterface emailServiceInterface;
    private final AuditLogServiceInterface auditLogServiceInterface;
    private final CurrentUserServiceInterface currentUserServiceInterface;
    private final PayrollRepository payrollRepository;

    @Override
    public List<ShiftResponseDTO> createShifts(List<ShiftRequestDTO> requestDTOs) {

        List<Shift> shifts = requestDTOs.stream()
                .map(requestDTO -> {

                    boolean exists = shiftRepository
                            .existsByBranchIdAndShiftNameIgnoreCaseAndDeletedAtIsNull(
                                    requestDTO.getBranchId(),
                                    requestDTO.getShiftName()
                            );

                    if (exists) {
                        throw new DuplicateResourceException(
                                "Shift already exists in this branch: " + requestDTO.getShiftName()
                        );
                    }

                    Shift shift = AttendanceMapper.toShiftEntity(requestDTO);

                    shift.setCreatedBy(
                            currentUserServiceInterface.getCurrentUserId()
                    );

                    return shift;
                })
                .toList();

        return shiftRepository.saveAll(shifts)
                .stream()
                .map(AttendanceMapper::toShiftResponse)
                .toList();
    }

    @Override
    public List<ShiftResponseDTO> getShifts(UUID organizationId, UUID branchId) {

        return shiftRepository
                .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .map(AttendanceMapper::toShiftResponse)
                .toList();
    }

    @Override
    public List<WorkScheduleResponseDTO> assignWorkSchedules(
            List<WorkScheduleRequestDTO> requestDTOs
    ) {

        List<WorkSchedule> schedules = requestDTOs.stream()
                .map(requestDTO -> {

                    getActiveEmployee(
                            requestDTO.getEmployeeId(),
                            requestDTO.getOrganizationId(),
                            requestDTO.getBranchId()
                    );

                    shiftRepository
                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    requestDTO.getShiftId(),
                                    requestDTO.getOrganizationId(),
                                    requestDTO.getBranchId()
                            )
                            .orElseThrow(() -> new ResourceNotFoundException("Shift not found"));

                    closeExistingWorkSchedules(requestDTO);

                    WorkSchedule schedule =
                            AttendanceMapper.toWorkScheduleEntity(requestDTO);

                    schedule.setCreatedBy(
                            currentUserServiceInterface.getCurrentUserId()
                    );

                    return schedule;
                })
                .toList();

        return workScheduleRepository.saveAll(schedules)
                .stream()
                .map(this::buildWorkScheduleResponse)
                .toList();
    }

    @Override
    public List<WorkScheduleResponseDTO> getEmployeeWorkSchedules(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        getActiveEmployee(employeeId, organizationId, branchId);

        return workScheduleRepository
                .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildWorkScheduleResponse)
                .toList();
    }

    @Override
    public List<AttendanceResponseDTO> punchAttendance(
            List<AttendancePunchRequestDTO> requestDTOs
    ) {

        return requestDTOs.stream()
                .map(this::processSinglePunch)
                .toList();
    }

    @Override
    public List<AttendanceResponseDTO> getEmployeeAttendance(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        getActiveEmployee(employeeId, organizationId, branchId);

        return attendanceRepository
                .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildAttendanceResponse)
                .toList();
    }

    @Override
    public List<AttendanceResponseDTO> getAttendanceByDate(
            UUID organizationId,
            UUID branchId,
            LocalDate attendanceDate
    ) {

        return attendanceRepository
                .findByOrganizationIdAndBranchIdAndAttendanceDateAndDeletedAtIsNull(
                        organizationId,
                        branchId,
                        attendanceDate
                )
                .stream()
                .map(this::buildAttendanceResponse)
                .toList();
    }

    @Override
    public AttendanceRegularizationResponseDTO requestRegularization(
            AttendanceRegularizationRequestDTO requestDTO
    ) {

        Employee employee = getActiveEmployee(
                requestDTO.getEmployeeId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId()
        );

        Attendance attendance = attendanceRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        requestDTO.getAttendanceId(),
                        requestDTO.getOrganizationId(),
                        requestDTO.getBranchId()
                )
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found"));

        if (
                attendance.getStatus()
                        == Attendance.AttendanceStatusType.HOLIDAY
                        ||
                        attendance.getStatus()
                                == Attendance.AttendanceStatusType.WEEKEND
                        ||
                        attendance.getStatus()
                                == Attendance.AttendanceStatusType.HOLIDAY_WORKED
                        ||
                        attendance.getStatus()
                                == Attendance.AttendanceStatusType.WEEKEND_WORKED
        ) {

            throw new InvalidRequestException(
                    "Attendance regularization is not allowed for holidays or weekends"
            );
        }


        if (
                attendance.getAttendanceDate()
                        .isBefore(
                                LocalDate.now().minusDays(30)
                        )
        ) {

            throw new InvalidRequestException(
                    "Attendance older than 30 days cannot be regularized"
            );
        }


        List<Payroll> payrolls =
                payrollRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employee.getReferenceId(),
                                requestDTO.getOrganizationId(),
                                requestDTO.getBranchId()
                        );

        boolean payrollLocked =
                payrolls.stream()
                        .anyMatch(payroll ->

                                !attendance.getAttendanceDate()
                                        .isBefore(payroll.getPayPeriodStart())

                                        &&

                                        !attendance.getAttendanceDate()
                                                .isAfter(payroll.getPayPeriodEnd())

                                        &&

                                        (
                                                payroll.getStatus()
                                                        == Payroll.PayrollStatus.PROCESSED

                                                        ||

                                                        payroll.getStatus()
                                                                == Payroll.PayrollStatus.LOCKED

                                                        ||

                                                        payroll.getStatus()
                                                                == Payroll.PayrollStatus.PAID
                                        )
                        );

        if (payrollLocked) {

            throw new InvalidRequestException(
                    "Attendance cannot be regularized because payroll already exists for this period"
            );
        }

        if (!attendance.getEmployeeId().equals(employee.getReferenceId())) {
            throw new InvalidRequestException("Attendance record does not belong to this employee");
        }

        AttendanceRegularization regularization =
                AttendanceMapper.toRegularizationEntity(requestDTO);

        regularization.setCreatedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        AttendanceRegularization savedRegularization =
                attendanceRegularizationRepository.save(regularization);

        if (employee.getManagerId() != null) {

            Employee manager =
                    getActiveEmployee(
                            employee.getManagerId(),
                            requestDTO.getOrganizationId(),
                            requestDTO.getBranchId()
                    );

            emailServiceInterface
                    .sendAttendanceRegularizationSubmittedEmail(
                            manager.getEmail(),
                            employee.getFirstName()
                                    + " "
                                    + employee.getLastName(),
                            attendance.getAttendanceDate().toString()
                    );
        }

        createRegularizationNotification(

                requestDTO.getOrganizationId(),

                requestDTO.getBranchId(),

                employee.getReferenceId(),

                "Attendance Regularization Submitted",

                "Your attendance regularization request has been submitted successfully.",

                currentUserServiceInterface.getCurrentUserId()
        );

        createRegularizationAuditLog(
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId(),
                currentUserServiceInterface.getCurrentUserId(),
                savedRegularization.getReferenceId(),
                "ATTENDANCE_REGULARIZATION_REQUESTED"
        );

        return AttendanceMapper.toRegularizationResponse(
                savedRegularization,
                employee,
                null
        );
    }
    @Override
    public AttendanceRegularizationResponseDTO approveRegularization(
            UUID regularizationId,
            AttendanceRegularizationReviewDTO requestDTO,
            UUID organizationId,
            UUID branchId
    ) {

        AttendanceRegularization regularization =
                getActiveRegularization(
                        regularizationId,
                        organizationId,
                        branchId
                );

        if (regularization.getStatus()
                != AttendanceRegularization.ApprovalStatus.PENDING) {

            throw new InvalidRequestException(
                    "Only pending regularization can be approved"
            );
        }

        Employee employee =
                getActiveEmployee(
                        regularization.getEmployeeId(),
                        organizationId,
                        branchId
                );

        UUID reviewerEmployeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID reviewerUserId =
                currentUserServiceInterface.getCurrentUserId();

        AppUser.UserRole role =
                currentUserServiceInterface.getCurrentRole();

        boolean isManager =
                employee.getManagerId() != null
                        &&
                        employee.getManagerId().equals(
                                reviewerEmployeeId
                        );

        boolean isHR =
                role == AppUser.UserRole.HR;

        boolean isAdmin =
                role == AppUser.UserRole.ADMIN;

        if (!isManager && !isHR && !isAdmin) {

            throw new InvalidRequestException(
                    "Only Manager, HR or Admin can approve regularization"
            );
        }

        Employee reviewer =
                getActiveEmployee(
                        reviewerEmployeeId,
                        organizationId,
                        branchId
                );

        Attendance attendance =
                attendanceRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                regularization.getAttendanceId(),
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Attendance record not found"
                                )
                        );


        List<Payroll> payrolls =
                payrollRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employee.getReferenceId(),
                                organizationId,
                                branchId
                        );

        boolean payrollLocked =
                payrolls.stream()
                        .anyMatch(payroll ->

                                !attendance.getAttendanceDate()
                                        .isBefore(payroll.getPayPeriodStart())

                                        &&

                                        !attendance.getAttendanceDate()
                                                .isAfter(payroll.getPayPeriodEnd())

                                        &&

                                        (
                                                payroll.getStatus()
                                                        == Payroll.PayrollStatus.PROCESSED

                                                        ||

                                                        payroll.getStatus()
                                                                == Payroll.PayrollStatus.LOCKED

                                                        ||

                                                        payroll.getStatus()
                                                                == Payroll.PayrollStatus.PAID
                                        )
                        );

        if (payrollLocked) {

            throw new InvalidRequestException(
                    "Attendance cannot be regularized because payroll is already locked or paid"
            );
        }

        /*
         * Prevent attendance changes after payroll lock/payment
         */

        /*
         * Apply requested values
         */
        if (regularization.getRequestedClockIn() != null) {

            attendance.setClockIn(
                    regularization.getRequestedClockIn()
            );
        }

        if (regularization.getRequestedClockOut() != null) {

            attendance.setClockOut(
                    regularization.getRequestedClockOut()
            );
        }

        /*
         * Validate duration
         */
        if (attendance.getClockIn() != null
                && attendance.getClockOut() != null) {

            long minutes = Duration.between(
                    attendance.getClockIn(),
                    attendance.getClockOut()
            ).toMinutes();

            if (minutes < 0) {

                throw new InvalidRequestException(
                        "Clock-out cannot be before clock-in"
                );
            }

            if (minutes > 1440) {

                throw new InvalidRequestException(
                        "Regularization cannot create attendance greater than 24 hours"
                );
            }
        }

        attendance.setRegularized(true);

        attendance.setModifiedAt(LocalDateTime.now());

        attendance.setModifiedBy(reviewerUserId);

        recalculateAttendanceFlags(attendance);

        calculateWorkingHoursAndStatus(attendance);

        Attendance savedAttendance =
                attendanceRepository.save(attendance);

        regularization.setStatus(
                AttendanceRegularization.ApprovalStatus.APPROVED
        );

        regularization.setReviewedBy(
                reviewerEmployeeId
        );

        regularization.setReviewerComments(
                requestDTO.getReviewerComments()
        );

        regularization.setModifiedAt(
                LocalDateTime.now()
        );

        regularization.setModifiedBy(
                reviewerUserId
        );

        AttendanceRegularization savedRegularization =
                attendanceRegularizationRepository
                        .save(regularization);

        emailServiceInterface
                .sendAttendanceRegularizationApprovedEmail(
                        employee.getEmail(),
                        employee.getFirstName()
                                + " "
                                + employee.getLastName(),
                        savedAttendance.getAttendanceDate().toString()
                );

        createRegularizationNotification(
                organizationId,
                branchId,
                employee.getReferenceId(),
                "Attendance Regularization Approved",
                "Your attendance regularization request has been approved.",
                reviewerUserId
        );

        createRegularizationAuditLog(
                organizationId,
                branchId,
                reviewerUserId,
                savedRegularization.getReferenceId(),
                "ATTENDANCE_REGULARIZATION_APPROVED"
        );

        return AttendanceMapper.toRegularizationResponse(
                savedRegularization,
                employee,
                reviewer
        );
    }

    @Override
    public void autoProcessAttendance(
            AttendanceAutoProcessRequestDTO requestDTO
    ) {

        List<Employee> employees =
                employeeRepository.findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        requestDTO.getOrganizationId(),
                        requestDTO.getBranchId()
                );

        for (Employee employee : employees) {


            Attendance incompleteAttendance =
                    attendanceRepository
                            .findByEmployeeIdAndAttendanceDateAndDeletedAtIsNull(
                                    employee.getReferenceId(),
                                    requestDTO.getAttendanceDate()
                            )
                            .orElse(null);

            if (incompleteAttendance != null
                    &&
                    incompleteAttendance.getClockIn() != null
                    &&
                    incompleteAttendance.getClockOut() == null) {

                emailServiceInterface
                        .sendMissingPunchOutEmail(
                                employee.getEmail(),
                                employee.getFirstName()
                                        + " "
                                        + employee.getLastName(),
                                requestDTO.getAttendanceDate().toString()
                        );
            }

            boolean attendanceExists =
                    attendanceRepository
                            .existsByEmployeeIdAndAttendanceDateAndDeletedAtIsNull(
                                    employee.getReferenceId(),
                                    requestDTO.getAttendanceDate()
                            );

            if (attendanceExists) {
                continue;
            }

            Attendance.AttendanceStatusType status =
                    determineAutoAttendanceStatus(
                            employee,
                            requestDTO.getAttendanceDate(),
                            requestDTO.getOrganizationId(),
                            requestDTO.getBranchId()
                    );

            Attendance attendance = Attendance.builder()
                    .organizationId(requestDTO.getOrganizationId())
                    .branchId(requestDTO.getBranchId())
                    .employeeId(employee.getReferenceId())
                    .attendanceDate(requestDTO.getAttendanceDate())
                    .status(status)
                    .workingHours(BigDecimal.ZERO)
                    .overtimeHours(BigDecimal.ZERO)
                    .regularized(false)
                    .createdAt(LocalDateTime.now())
                    .createdBy(null)
                    .build();

            Attendance savedAttendance =
                    attendanceRepository.save(attendance);

            if (status == Attendance.AttendanceStatusType.ABSENT) {

                emailServiceInterface
                        .sendAttendanceMarkedAbsentEmail(
                                employee.getEmail(),
                                employee.getFirstName()
                                        + " "
                                        + employee.getLastName(),
                                requestDTO.getAttendanceDate().toString()
                        );
            }
        }
    }

    private Attendance.AttendanceStatusType determineAutoAttendanceStatus(
            Employee employee,
            LocalDate attendanceDate,
            UUID organizationId,
            UUID branchId
    ) {

        boolean approvedLeaveExists =
                leaveRequestRepository
                        .findByEmployeeIdAndStatusAndDeletedAtIsNull(
                                employee.getReferenceId(),
                                LeaveRequest.LeaveStatus.APPROVED
                        )
                        .stream()
                        .anyMatch(leave ->
                                !attendanceDate.isBefore(leave.getStartDate()) &&
                                        !attendanceDate.isAfter(leave.getEndDate())
                        );

        if (approvedLeaveExists) {
            return Attendance.AttendanceStatusType.ON_LEAVE;
        }

        return getNonWorkingDayStatus(
                organizationId,
                branchId,
                attendanceDate
        );
    }
    @Override
    public AttendanceRegularizationResponseDTO rejectRegularization(
            UUID regularizationId,
            AttendanceRegularizationReviewDTO requestDTO,
            UUID organizationId,
            UUID branchId
    ) {

        AttendanceRegularization regularization =
                getActiveRegularization(
                        regularizationId,
                        organizationId,
                        branchId
                );

        if (regularization.getStatus()
                != AttendanceRegularization.ApprovalStatus.PENDING) {

            throw new InvalidRequestException(
                    "Only pending regularization can be rejected"
            );
        }

        Employee employee =
                getActiveEmployee(
                        regularization.getEmployeeId(),
                        organizationId,
                        branchId
                );

        UUID reviewerEmployeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID reviewerUserId =
                currentUserServiceInterface.getCurrentUserId();

        AppUser.UserRole role =
                currentUserServiceInterface.getCurrentRole();

        boolean isManager =
                employee.getManagerId() != null
                        &&
                        employee.getManagerId().equals(
                                reviewerEmployeeId
                        );

        boolean isHR =
                role == AppUser.UserRole.HR;

        boolean isAdmin =
                role == AppUser.UserRole.ADMIN;

        if (!isManager && !isHR && !isAdmin) {

            throw new InvalidRequestException(
                    "Only Manager, HR or Admin can reject regularization"
            );
        }

        Employee reviewer =
                getActiveEmployee(
                        reviewerEmployeeId,
                        organizationId,
                        branchId
                );

        regularization.setStatus(
                AttendanceRegularization.ApprovalStatus.REJECTED
        );

        regularization.setReviewedBy(
                reviewerEmployeeId
        );

        regularization.setReviewerComments(
                requestDTO.getReviewerComments()
        );

        regularization.setModifiedAt(
                LocalDateTime.now()
        );

        regularization.setModifiedBy(
                reviewerUserId
        );

        AttendanceRegularization savedRegularization =
                attendanceRegularizationRepository
                        .save(regularization);

        Attendance attendance =
                attendanceRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                regularization.getAttendanceId(),
                                organizationId,
                                branchId
                        )
                        .orElse(null);

        emailServiceInterface
                .sendAttendanceRegularizationRejectedEmail(
                        employee.getEmail(),
                        employee.getFirstName()
                                + " "
                                + employee.getLastName(),
                        attendance != null
                                ? attendance.getAttendanceDate().toString()
                                : "N/A",
                        requestDTO.getReviewerComments()
                );

        createRegularizationNotification(
                organizationId,
                branchId,
                employee.getReferenceId(),
                "Attendance Regularization Rejected",
                "Your attendance regularization request has been rejected.",
                reviewerUserId
        );

        createRegularizationAuditLog(
                organizationId,
                branchId,
                reviewerUserId,
                savedRegularization.getReferenceId(),
                "ATTENDANCE_REGULARIZATION_REJECTED"
        );

        return AttendanceMapper.toRegularizationResponse(
                savedRegularization,
                employee,
                reviewer
        );
    }

    @Override
    public List<AttendanceRegularizationResponseDTO> getRegularizations(

            UUID organizationId,

            UUID branchId,

            AttendanceRegularization.ApprovalStatus status,

            UUID employeeId
    ) {

        List<AttendanceRegularization> regularizations;

        /*
         * Filter by status
         */
        if (status != null) {

            regularizations =
                    attendanceRegularizationRepository
                            .findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                    organizationId,
                                    branchId,
                                    status
                            );

        } else {

            regularizations =
                    attendanceRegularizationRepository
                            .findAll()
                            .stream()
                            .filter(regularization ->
                                    regularization.getDeletedAt() == null
                                            &&
                                            regularization.getOrganizationId().equals(
                                                    organizationId
                                            )
                                            &&
                                            regularization.getBranchId().equals(
                                                    branchId
                                            )
                            )
                            .toList();
        }

        /*
         * Filter by employee
         */
        if (employeeId != null) {

            regularizations =
                    regularizations.stream()
                            .filter(regularization ->
                                    regularization.getEmployeeId().equals(
                                            employeeId
                                    )
                            )
                            .toList();
        }

        return regularizations.stream()
                .map(this::buildRegularizationResponse)
                .toList();
    }

    private AttendanceResponseDTO processSinglePunch(AttendancePunchRequestDTO requestDTO) {

        Employee employee = getActiveEmployee(
                requestDTO.getEmployeeId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId()
        );

        AttendanceRawLog rawLog = AttendanceMapper.toAttendanceRawLogEntity(requestDTO);
        rawLog.setCreatedBy(
                currentUserServiceInterface.getCurrentUserId()
        );
        attendanceRawLogRepository.save(rawLog);

        LocalDate attendanceDate = requestDTO.getLogTime().toLocalDate();

        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndAttendanceDateAndDeletedAtIsNull(
                        employee.getReferenceId(),
                        attendanceDate
                )
                .orElseGet(() -> Attendance.builder()
                        .organizationId(requestDTO.getOrganizationId())
                        .branchId(requestDTO.getBranchId())
                        .employeeId(employee.getReferenceId())
                        .attendanceDate(attendanceDate)
                        .source(requestDTO.getSource())
                        .status(getNonWorkingDayStatus(
                                requestDTO.getOrganizationId(),
                                requestDTO.getBranchId(),
                                attendanceDate
                        ))
                        .workingHours(BigDecimal.ZERO)
                        .overtimeHours(BigDecimal.ZERO)
                        .regularized(false)
                        .createdAt(LocalDateTime.now())
                        .createdBy(
                                currentUserServiceInterface.getCurrentUserId()
                        )
                        .build());

        /*
         * Prevent future punch
         */
        if (requestDTO.getLogTime().isAfter(LocalDateTime.now())) {

            throw new InvalidRequestException(
                    "Future attendance punch is not allowed"
            );
        }

        /*
         * IN Punch
         */
        if (requestDTO.getDirection()
                == AttendanceRawLog.AttendanceDirectionType.IN) {

            /*
             * Prevent duplicate IN
             */
            if (attendance.getClockIn() != null) {

                throw new DuplicateResourceException(
                        "Employee already punched IN for this date"
                );
            }

            attendance.setClockIn(requestDTO.getLogTime());

            createRegularizationNotification(
                    requestDTO.getOrganizationId(),
                    requestDTO.getBranchId(),
                    employee.getReferenceId(),
                    "Punch In Recorded",
                    "Punch In recorded at "
                            + requestDTO.getLogTime().toLocalTime(),
                    currentUserServiceInterface.getCurrentUserId()
            );
        }

        /*
         * OUT Punch
         */
        if (requestDTO.getDirection()
                == AttendanceRawLog.AttendanceDirectionType.OUT) {

            /*
             * Prevent OUT before IN
             */
            if (attendance.getClockIn() == null) {

                throw new InvalidRequestException(
                        "Cannot punch OUT before punching IN"
                );
            }

            /*
             * Prevent duplicate OUT
             */
            if (attendance.getClockOut() != null) {

                throw new DuplicateResourceException(
                        "Employee already punched OUT for this date"
                );
            }

            /*
             * Prevent OUT before IN time
             */
            if (requestDTO.getLogTime()
                    .isBefore(attendance.getClockIn())) {

                throw new InvalidRequestException(
                        "Clock-out time cannot be before clock-in time"
                );
            }

            attendance.setClockOut(requestDTO.getLogTime());

            createRegularizationNotification(
                    requestDTO.getOrganizationId(),
                    requestDTO.getBranchId(),
                    employee.getReferenceId(),
                    "Punch Out Recorded",
                    "Punch Out recorded at "
                            + requestDTO.getLogTime().toLocalTime(),
                    currentUserServiceInterface.getCurrentUserId()
            );
        }

        /*
         * Late mark logic
         */
        if (attendance.getClockIn() != null) {

            Shift shift =
                    getEmployeeShift(
                            employee.getReferenceId(),
                            attendanceDate
                    );

            LocalTime lateThreshold =
                    shift.getStartTime()
                            .plusMinutes(
                                    shift.getLateGraceMinutes()
                            );

            if (attendance.getClockIn()
                    .toLocalTime()
                    .isAfter(lateThreshold)) {

                attendance.setLateMark(true);

                attendance.setRemarks(
                        "Late by employee"
                );
            }
        }

        /*
         * Early logout logic
         */
        if (attendance.getClockOut() != null) {

            Shift shift =
                    getEmployeeShift(
                            employee.getReferenceId(),
                            attendanceDate
                    );

            LocalTime earlyLogoutThreshold =
                    shift.getEndTime();

            if (attendance.getClockOut()
                    .toLocalTime()
                    .isBefore(earlyLogoutThreshold)) {

                attendance.setEarlyLogout(true);

                String existingRemarks =
                        attendance.getRemarks();

                if (existingRemarks == null) {

                    attendance.setRemarks(
                            "Early logout by employee"
                    );

                } else {

                    attendance.setRemarks(
                            existingRemarks
                                    + ", Early logout"
                    );
                }
            }
        }

        attendance.setSource(requestDTO.getSource());
        attendance.setModifiedAt(LocalDateTime.now());
        attendance.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        calculateWorkingHoursAndStatus(attendance);

        Attendance savedAttendance = attendanceRepository.save(attendance);

        createAttendanceAuditLog(
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId(),
                currentUserServiceInterface.getCurrentUserId(),
                savedAttendance.getReferenceId(),
                requestDTO.getDirection()
                        == AttendanceRawLog.AttendanceDirectionType.IN
                        ? "ATTENDANCE_PUNCH_IN"
                        : "ATTENDANCE_PUNCH_OUT"
        );

        if (
                savedAttendance.getOvertimeHours() != null
                        &&
                        savedAttendance.getOvertimeHours()
                                .compareTo(BigDecimal.ZERO) > 0
        ) {

            emailServiceInterface
                    .sendAttendanceOvertimeEmail(
                            employee.getEmail(),
                            employee.getFirstName()
                                    + " "
                                    + employee.getLastName(),
                            savedAttendance.getAttendanceDate().toString(),
                            savedAttendance.getOvertimeHours().toString()
                    );
        }

        return AttendanceMapper.toAttendanceResponse(savedAttendance, employee);
    }

    private void closeExistingWorkSchedules(WorkScheduleRequestDTO requestDTO) {

        List<WorkSchedule> existingSchedules =
                workScheduleRepository.findByEmployeeIdAndDeletedAtIsNull(
                        requestDTO.getEmployeeId()
                );

        for (WorkSchedule existingSchedule : existingSchedules) {

            boolean sameOrOverlapping =
                    existingSchedule.getEffectiveTo() == null ||
                            !existingSchedule.getEffectiveTo().isBefore(requestDTO.getEffectiveFrom());

            boolean oldStartsBeforeNew =
                    existingSchedule.getEffectiveFrom().isBefore(requestDTO.getEffectiveFrom());

            if (sameOrOverlapping && oldStartsBeforeNew) {
                existingSchedule.setEffectiveTo(requestDTO.getEffectiveFrom().minusDays(1));
                existingSchedule.setModifiedAt(LocalDateTime.now());
                existingSchedule.setModifiedBy(
                        currentUserServiceInterface.getCurrentUserId()
                );

                workScheduleRepository.save(existingSchedule);
            }
        }
    }

    private void calculateWorkingHoursAndStatus(Attendance attendance) {

        Attendance.AttendanceStatusType nonWorkingDayStatus =
                getNonWorkingDayStatus(
                        attendance.getOrganizationId(),
                        attendance.getBranchId(),
                        attendance.getAttendanceDate()
                );

        if (attendance.getClockIn() == null || attendance.getClockOut() == null) {

            attendance.setWorkingHours(BigDecimal.ZERO);

            attendance.setOvertimeHours(BigDecimal.ZERO);

            /*
             * Do not calculate attendance status
             * until both IN and OUT punches exist
             */
            if (attendance.getClockIn() != null
                    && attendance.getClockOut() == null) {

                attendance.setStatus(
                        Attendance.AttendanceStatusType.IN_PROGRESS
                );

                return;
            }

            if (nonWorkingDayStatus
                    == Attendance.AttendanceStatusType.WEEKEND) {

                attendance.setStatus(
                        Attendance.AttendanceStatusType.WEEKEND_WORKED
                );

            }
            else if (
                    nonWorkingDayStatus
                            == Attendance.AttendanceStatusType.HOLIDAY
            ) {

                attendance.setStatus(
                        Attendance.AttendanceStatusType.HOLIDAY_WORKED
                );
            } else {

                attendance.setStatus(
                        Attendance.AttendanceStatusType.ABSENT
                );
            }

            return;
        }

        long minutes = Duration.between(
                attendance.getClockIn(),
                attendance.getClockOut()
        ).toMinutes();

        if (minutes < 0) {

            throw new InvalidRequestException(
                    "Clock-out cannot be before clock-in"
            );
        }

        if (minutes > 1440) {

            throw new InvalidRequestException(
                    "Clock-out cannot be more than 24 hours after clock-in"
            );
        }


        BigDecimal hours = BigDecimal.valueOf(minutes)
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

        attendance.setWorkingHours(hours);

        Shift shift =
                getEmployeeShift(
                        attendance.getEmployeeId(),
                        attendance.getAttendanceDate()
                );

        if (hours.compareTo(
                shift.getMinimumPresentHours()
        ) >= 0) {

            attendance.setStatus(
                    Attendance.AttendanceStatusType.PRESENT
            );

        } else if (hours.compareTo(
                shift.getMinimumHalfDayHours()
        ) >= 0) {

            attendance.setStatus(
                    Attendance.AttendanceStatusType.HALF_DAY
            );

        } else {

            attendance.setStatus(
                    Attendance.AttendanceStatusType.ABSENT
            );
        }

        if (nonWorkingDayStatus
                == Attendance.AttendanceStatusType.WEEKEND
                ||
                nonWorkingDayStatus
                        == Attendance.AttendanceStatusType.HOLIDAY) {

            attendance.setStatus(nonWorkingDayStatus);

            return;
        }

        if (hours.compareTo(
                shift.getMinimumPresentHours()
        ) > 0) {

            attendance.setOvertimeHours(
                    hours.subtract(
                            shift.getMinimumPresentHours()
                    )
            );

        } else {

            attendance.setOvertimeHours(
                    BigDecimal.ZERO
            );
        }
    }

    private Attendance.AttendanceStatusType getNonWorkingDayStatus(
            UUID organizationId,
            UUID branchId,
            LocalDate attendanceDate
    ) {

        boolean isHoliday = holidayCalendarRepository
                .findByHolidayDateAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        attendanceDate,
                        organizationId,
                        branchId
                )
                .isPresent();

        if (isHoliday) {
            return Attendance.AttendanceStatusType.HOLIDAY;
        }

        WeekendPolicy weekendPolicy =
                weekendPolicyRepository
                        .findByOrganizationIdAndBranchIdAndActiveTrueAndDeletedAtIsNull(
                                organizationId,
                                branchId
                        )
                        .orElse(null);

        if (weekendPolicy == null) {
            DayOfWeek dayOfWeek = attendanceDate.getDayOfWeek();

            if (dayOfWeek == DayOfWeek.SATURDAY ||
                    dayOfWeek == DayOfWeek.SUNDAY) {
                return Attendance.AttendanceStatusType.WEEKEND;
            }

            return Attendance.AttendanceStatusType.ABSENT;
        }

        DayOfWeek dayOfWeek = attendanceDate.getDayOfWeek();

        boolean isWeekend = switch (dayOfWeek) {
            case MONDAY -> Boolean.TRUE.equals(weekendPolicy.getMondayOff());
            case TUESDAY -> Boolean.TRUE.equals(weekendPolicy.getTuesdayOff());
            case WEDNESDAY -> Boolean.TRUE.equals(weekendPolicy.getWednesdayOff());
            case THURSDAY -> Boolean.TRUE.equals(weekendPolicy.getThursdayOff());
            case FRIDAY -> Boolean.TRUE.equals(weekendPolicy.getFridayOff());
            case SATURDAY -> Boolean.TRUE.equals(weekendPolicy.getSaturdayOff());
            case SUNDAY -> Boolean.TRUE.equals(weekendPolicy.getSundayOff());
        };

        if (isWeekend) {
            return Attendance.AttendanceStatusType.WEEKEND;
        }

        return Attendance.AttendanceStatusType.ABSENT;
    }


    private void createRegularizationNotification(

            UUID organizationId,

            UUID branchId,

            UUID employeeId,

            String title,

            String message,

            UUID createdBy
    ) {

        NotificationRequestDTO notificationRequestDTO =
                NotificationRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .employeeId(employeeId)
                        .title(title)
                        .message(message)
                        .createdBy(createdBy)
                        .build();

        notificationServiceInterface
                .createNotification(notificationRequestDTO);
    }

    private void createRegularizationAuditLog(

            UUID organizationId,

            UUID branchId,

            UUID performerId,

            UUID recordId,

            String actionType
    ){

        AuditLogRequestDTO auditLogRequestDTO =
                AuditLogRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .performerId(performerId)
                        .tableName("attendance_regularization")
                        .recordId(recordId)
                        .actionType(actionType)
                        .build();

        auditLogServiceInterface
                .createAuditLog(auditLogRequestDTO);
    }

    private void createAttendanceAuditLog(

            UUID organizationId,

            UUID branchId,

            UUID performerId,

            UUID recordId,

            String actionType
    ) {

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .performerId(performerId)
                        .tableName("attendance")
                        .recordId(recordId)
                        .actionType(actionType)
                        .build()
        );
    }

    private Employee getActiveEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        Employee employee =
                employeeRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee not found"
                                )
                        );

        if (employee.getStatus() != Employee.EmployeeStatus.ACTIVE) {

            throw new InvalidRequestException(
                    "Inactive employee cannot perform attendance operations"
            );
        }

        return employee;
    }

    private AttendanceRegularization getActiveRegularization(
            UUID regularizationId,
            UUID organizationId,
            UUID branchId
    ) {

        return attendanceRegularizationRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        regularizationId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Regularization request not found"));
    }

    private WorkScheduleResponseDTO buildWorkScheduleResponse(
            WorkSchedule workSchedule
    ) {

        Employee employee = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        workSchedule.getEmployeeId(),
                        workSchedule.getOrganizationId(),
                        workSchedule.getBranchId()
                )
                .orElse(null);

        Shift shift = workSchedule.getShiftId() == null
                ? null
                : shiftRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        workSchedule.getShiftId(),
                        workSchedule.getOrganizationId(),
                        workSchedule.getBranchId()
                )
                .orElse(null);

        return AttendanceMapper.toWorkScheduleResponse(
                workSchedule,
                employee,
                shift
        );
    }

    private AttendanceResponseDTO buildAttendanceResponse(Attendance attendance) {

        Employee employee = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        attendance.getEmployeeId(),
                        attendance.getOrganizationId(),
                        attendance.getBranchId()
                )
                .orElse(null);

        return AttendanceMapper.toAttendanceResponse(attendance, employee);
    }

    private AttendanceRegularizationResponseDTO buildRegularizationResponse(
            AttendanceRegularization regularization
    ) {

        Employee employee = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        regularization.getEmployeeId(),
                        regularization.getOrganizationId(),
                        regularization.getBranchId()
                )
                .orElse(null);

        Employee reviewer = regularization.getReviewedBy() == null
                ? null
                : employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        regularization.getReviewedBy(),
                        regularization.getOrganizationId(),
                        regularization.getBranchId()
                )
                .orElse(null);

        return AttendanceMapper.toRegularizationResponse(
                regularization,
                employee,
                reviewer
        );
    }



    @Override
    public AttendanceSummaryResponseDTO getAttendanceSummary(
            UUID employeeId,
            UUID organizationId,
            UUID branchId,
            LocalDate startDate,
            LocalDate endDate
    ) {

        List<Attendance> attendances =
                attendanceRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndAttendanceDateBetweenAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId,
                                startDate,
                                endDate
                        );

        Employee employee =
                employeeRepository
                        .findByReferenceIdAndDeletedAtIsNull(
                                employeeId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee not found"
                                )
                        );

        long totalPresentDays =
                attendances.stream()
                        .filter(attendance ->
                                attendance.getStatus()
                                        == Attendance.AttendanceStatusType.PRESENT
                        )
                        .count();

        long totalAbsentDays =
                attendances.stream()
                        .filter(attendance ->
                                attendance.getStatus()
                                        == Attendance.AttendanceStatusType.ABSENT
                        )
                        .count();

        long totalHalfDays =
                attendances.stream()
                        .filter(attendance ->
                                attendance.getStatus()
                                        == Attendance.AttendanceStatusType.HALF_DAY
                        )
                        .count();

        long totalLateMarks =
                attendances.stream()
                        .filter(attendance ->
                                Boolean.TRUE.equals(
                                        attendance.getLateMark()
                                )
                        )
                        .count();

        long totalEarlyLogouts =
                attendances.stream()
                        .filter(attendance ->
                                Boolean.TRUE.equals(
                                        attendance.getEarlyLogout()
                                )
                        )
                        .count();

        BigDecimal totalWorkingHours =
                attendances.stream()
                        .map(Attendance::getWorkingHours)
                        .filter(java.util.Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalOvertimeHours =
                attendances.stream()
                        .map(Attendance::getOvertimeHours)
                        .filter(java.util.Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        long workingDays =
                attendances.stream()
                        .filter(a ->
                                a.getStatus()
                                        != Attendance.AttendanceStatusType.WEEKEND
                                        &&
                                        a.getStatus()
                                                != Attendance.AttendanceStatusType.HOLIDAY
                        )
                        .count();
        double attendancePercentage =
                workingDays == 0
                        ? 0
                        :
                        (
                                (
                                        totalPresentDays
                                                + (totalHalfDays * 0.5)
                                )
                                        /
                                        workingDays
                        ) * 100;

        return AttendanceSummaryResponseDTO.builder()
                .employeeId(employee.getReferenceId())
                .employeeName(
                        employee.getLastName() == null
                                ? employee.getFirstName()
                                : employee.getFirstName()
                                + " "
                                + employee.getLastName()
                )
                .employeeCode(employee.getEmployeeCode())
                .totalPresentDays(totalPresentDays)
                .totalAbsentDays(totalAbsentDays)
                .totalHalfDays(totalHalfDays)
                .totalLateMarks(totalLateMarks)
                .totalEarlyLogouts(totalEarlyLogouts)
                .totalWorkingHours(totalWorkingHours)
                .totalOvertimeHours(totalOvertimeHours)
                .attendancePercentage(attendancePercentage)
                .build();
    }


    @Override
    public Page<AttendanceResponseDTO> getAttendances(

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
    ) {

        Sort sort =
                sortDir.equalsIgnoreCase("desc")
                        ? Sort.by(sortBy).descending()
                        : Sort.by(sortBy).ascending();

        Pageable pageable =
                PageRequest.of(page, size, sort);

        Specification<Attendance> specification =
                (root, query, criteriaBuilder) -> {

                    List<Predicate> predicates =
                            new ArrayList<>();

                    predicates.add(
                            criteriaBuilder.equal(
                                    root.get("organizationId"),
                                    organizationId
                            )
                    );

                    predicates.add(
                            criteriaBuilder.equal(
                                    root.get("branchId"),
                                    branchId
                            )
                    );

                    predicates.add(
                            criteriaBuilder.isNull(
                                    root.get("deletedAt")
                            )
                    );

                    if (employeeId != null) {

                        predicates.add(
                                criteriaBuilder.equal(
                                        root.get("employeeId"),
                                        employeeId
                                )
                        );
                    }

                    if (status != null) {

                        predicates.add(
                                criteriaBuilder.equal(
                                        root.get("status"),
                                        status
                                )
                        );
                    }

                    if (startDate != null) {

                        predicates.add(
                                criteriaBuilder.greaterThanOrEqualTo(
                                        root.get("attendanceDate"),
                                        startDate
                                )
                        );
                    }

                    if (endDate != null) {

                        predicates.add(
                                criteriaBuilder.lessThanOrEqualTo(
                                        root.get("attendanceDate"),
                                        endDate
                                )
                        );
                    }

                    return criteriaBuilder.and(
                            predicates.toArray(
                                    new Predicate[0]
                            )
                    );
                };

        return attendanceRepository
                .findAll(specification, pageable)
                .map(attendance -> {

                    Employee employee =
                            employeeRepository
                                    .findByReferenceIdAndDeletedAtIsNull(
                                            attendance.getEmployeeId()
                                    )
                                    .orElse(null);

                    return AttendanceMapper.toAttendanceResponse(
                            attendance,
                            employee
                    );
                });
    }
    @Override
    public List<AttendanceRawLogResponseDTO> getEmployeeRawLogs(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        Employee employee =
                getActiveEmployee(
                        employeeId,
                        organizationId,
                        branchId
                );

        return attendanceRawLogRepository
                .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .sorted(
                        java.util.Comparator.comparing(
                                AttendanceRawLog::getLogTime
                        ).reversed()
                )
                .map(rawLog ->
                        AttendanceMapper.toAttendanceRawLogResponse(
                                rawLog,
                                employee
                        )
                )
                .toList();
    }
    @Override
    public List<AttendanceRawLogResponseDTO> getRawLogsByDate(

            UUID organizationId,

            UUID branchId,

            LocalDate attendanceDate
    ) {

        return attendanceRawLogRepository
                .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .filter(rawLog ->
                        rawLog.getLogTime()
                                .toLocalDate()
                                .equals(attendanceDate)
                )
                .map(rawLog -> {

                    Employee employee =
                            employeeRepository
                                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                            rawLog.getEmployeeId(),
                                            organizationId,
                                            branchId
                                    )
                                    .orElse(null);

                    return AttendanceMapper.toAttendanceRawLogResponse(
                            rawLog,
                            employee
                    );
                })
                .toList();
    }
    private void recalculateAttendanceFlags(
            Attendance attendance
    ) {

        attendance.setLateMark(false);
        attendance.setEarlyLogout(false);
        attendance.setRemarks(null);

        Shift shift =
                getEmployeeShift(
                        attendance.getEmployeeId(),
                        attendance.getAttendanceDate()
                );

        if (attendance.getClockIn() != null) {

            LocalTime lateThreshold =
                    shift.getStartTime()
                            .plusMinutes(
                                    shift.getLateGraceMinutes()
                            );

            if (attendance.getClockIn()
                    .toLocalTime()
                    .isAfter(lateThreshold)) {

                attendance.setLateMark(true);

                attendance.setRemarks(
                        "Late by employee"
                );
            }
        }

        if (attendance.getClockOut() != null) {

            LocalTime earlyLogoutThreshold =
                    shift.getEndTime();

            if (attendance.getClockOut()
                    .toLocalTime()
                    .isBefore(earlyLogoutThreshold)) {

                attendance.setEarlyLogout(true);

                if (attendance.getRemarks() == null) {

                    attendance.setRemarks(
                            "Early logout by employee"
                    );

                } else {

                    attendance.setRemarks(
                            attendance.getRemarks()
                                    + ", Early logout"
                    );
                }
            }
        }
    }

    private Shift getEmployeeShift(
            UUID employeeId,
            LocalDate attendanceDate
    ) {

        WorkSchedule workSchedule =
                workScheduleRepository
                        .findByEmployeeIdAndDeletedAtIsNull(
                                employeeId
                        )
                        .stream()
                        .filter(schedule ->

                                !attendanceDate.isBefore(
                                        schedule.getEffectiveFrom()
                                )

                                        &&

                                        (

                                                schedule.getEffectiveTo() == null

                                                        ||

                                                        !attendanceDate.isAfter(
                                                                schedule.getEffectiveTo()
                                                        )
                                        )
                        )
                        .findFirst()
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Work schedule not found"
                                )
                        );

        return shiftRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        workSchedule.getShiftId(),
                        workSchedule.getOrganizationId(),
                        workSchedule.getBranchId()
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Shift not found"
                        )
                );
    }
}
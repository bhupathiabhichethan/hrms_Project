package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.PayrollProcessRequestDTO;
import com.hrms.hrms_backend.dto.response.PayrollCalculationResponseDTO;
import com.hrms.hrms_backend.dto.response.PayrollItemDataResponseDTO;
import com.hrms.hrms_backend.entity.*;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.repository.*;
import com.hrms.hrms_backend.service.interfaces.PayrollCalculationServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PayrollCalculationServiceImplementation
        implements PayrollCalculationServiceInterface {

    private final AttendanceRepository attendanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final EmployeeSalaryStructureRepository employeeSalaryStructureRepository;
    private final SalaryComponentRepository salaryComponentRepository;
    private final HolidayCalendarRepository holidayCalendarRepository;

    private final WeekendPolicyRepository weekendPolicyRepository;
    private static final BigDecimal STANDARD_WORKING_HOURS_PER_DAY =
            BigDecimal.valueOf(8);

    private static final BigDecimal OVERTIME_MULTIPLIER =
            BigDecimal.valueOf(1.5);

    private static final BigDecimal PF_PERCENTAGE =
            BigDecimal.valueOf(12);//PF percentage

    @Override
    public PayrollCalculationResponseDTO calculatePayroll(
            PayrollProcessRequestDTO requestDTO
    ) {

        LocalDate startDate = requestDTO.getPayPeriodStart();
        LocalDate endDate = requestDTO.getPayPeriodEnd();

        int totalPeriodDays =
                (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;

        int expectedAttendanceDays = 0;

        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {

            boolean holiday =
                    isHoliday(
                            requestDTO.getOrganizationId(),
                            requestDTO.getBranchId(),
                            currentDate
                    );

            boolean weekend =
                    isWeekendOff(
                            requestDTO.getOrganizationId(),
                            requestDTO.getBranchId(),
                            currentDate
                    );

            if (!holiday && !weekend) {

                expectedAttendanceDays++;
            }

            currentDate = currentDate.plusDays(1);
        }


        List<Attendance> attendances =
                attendanceRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndAttendanceDateBetweenAndDeletedAtIsNull(
                                requestDTO.getEmployeeId(),
                                requestDTO.getOrganizationId(),
                                requestDTO.getBranchId(),
                                startDate,
                                endDate
                        );


        if (attendances.isEmpty()) {

            throw new InvalidRequestException(
                    "No attendance records found for payroll period"
            );
        }


        long attendanceCoverageDays =
                attendances.stream()
                        .map(Attendance::getAttendanceDate)
                        .distinct()
                        .count();

        if (attendanceCoverageDays < expectedAttendanceDays) {

            throw new InvalidRequestException(
                    "Attendance not finalized for complete payroll period"
            );
        }

        boolean hasIncompleteAttendance =
                attendances.stream()
                        .anyMatch(attendance ->
                                attendance.getStatus()
                                        == Attendance.AttendanceStatusType.IN_PROGRESS
                        );

        if (hasIncompleteAttendance) {

            throw new InvalidRequestException(
                    "Payroll cannot be processed because attendance is still in progress. Complete attendance regularization first."
            );
        }

        double presentDays = 0;
        double absentDays = 0;

        BigDecimal overtimeHours = BigDecimal.ZERO;

        for (Attendance attendance : attendances) {
            if (attendance.getStatus()
                    == Attendance.AttendanceStatusType.PRESENT) {

                presentDays++;
            } else if (attendance.getStatus()
                    == Attendance.AttendanceStatusType.HALF_DAY) {

                presentDays += 0.5;
                absentDays += 0.5;
            } else if (attendance.getStatus()
                    == Attendance.AttendanceStatusType.ABSENT) {

                absentDays++;
            } else if (attendance.getStatus()
                    == Attendance.AttendanceStatusType.ON_LEAVE) {

                // Leave already handled separately
            }

            if (attendance.getOvertimeHours() != null
                    && attendance.getOvertimeHours()
                    .compareTo(BigDecimal.ZERO) > 0) {
                overtimeHours =
                        overtimeHours.add(attendance.getOvertimeHours());
            }
        }

        List<LeaveRequest> approvedLeaves =
                leaveRequestRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndDeletedAtIsNull(
                                requestDTO.getEmployeeId(),
                                requestDTO.getOrganizationId(),
                                requestDTO.getBranchId(),
                                LeaveRequest.LeaveStatus.APPROVED,
                                endDate,
                                startDate
                        );

        double paidLeaveDays = 0;
        double unpaidLeaveDays = 0;

        Set<LocalDate> unpaidLeaveDates = new HashSet<>();

        for (LeaveRequest leaveRequest : approvedLeaves) {

            LeaveType leaveType =
                    leaveTypeRepository
                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    leaveRequest.getLeaveTypeId(),
                                    requestDTO.getOrganizationId(),
                                    requestDTO.getBranchId()
                            )
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Leave type not found"
                                    )
                            );

            double overlapDays = calculateOverlapDays(
                    leaveRequest.getStartDate(),
                    leaveRequest.getEndDate(),
                    startDate,
                    endDate
            );

            if (Boolean.TRUE.equals(leaveRequest.getHalfDay())) {
                overlapDays = 0.5;
            }

            Boolean paidLeave = leaveType.getPaidLeave();

            if (paidLeave == null || paidLeave) {

                paidLeaveDays += overlapDays;

            } else {

                unpaidLeaveDays += overlapDays;

                LocalDate overlapStart =
                        leaveRequest.getStartDate().isBefore(startDate)
                                ? startDate
                                : leaveRequest.getStartDate();

                LocalDate overlapEnd =
                        leaveRequest.getEndDate().isAfter(endDate)
                                ? endDate
                                : leaveRequest.getEndDate();

                LocalDate leaveDate = overlapStart;

                while (!leaveDate.isAfter(overlapEnd)) {

                    boolean holiday =
                            isHoliday(
                                    requestDTO.getOrganizationId(),
                                    requestDTO.getBranchId(),
                                    leaveDate
                            );

                    boolean weekend =
                            isWeekendOff(
                                    requestDTO.getOrganizationId(),
                                    requestDTO.getBranchId(),
                                    leaveDate
                            );

                    if (!holiday && !weekend) {
                        unpaidLeaveDates.add(leaveDate);
                    }

                    leaveDate = leaveDate.plusDays(1);
                }
            }
        }


        paidLeaveDays = Math.max(0, paidLeaveDays);
        unpaidLeaveDays = Math.max(0, unpaidLeaveDays);

        double effectiveAbsentDays = attendances.stream()
                .filter(attendance ->
                        attendance.getStatus()
                                == Attendance.AttendanceStatusType.ABSENT
                )
                .filter(attendance ->
                        !unpaidLeaveDates.contains(
                                attendance.getAttendanceDate()
                        )
                )
                .count();

        List<EmployeeSalaryStructure> salaryStructures =
                employeeSalaryStructureRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndEffectiveFromLessThanEqualAndDeletedAtIsNull(
                                requestDTO.getEmployeeId(),
                                requestDTO.getOrganizationId(),
                                requestDTO.getBranchId(),
                                endDate
                        )
                        .stream()
                        .filter(structure ->
                                structure.getEffectiveTo() == null
                                        || !structure.getEffectiveTo()
                                        .isBefore(startDate)
                        )
                        .toList();

        if (salaryStructures.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Salary structure not found for this employee"
            );
        }

        boolean validStructureExists =
                salaryStructures.stream()
                        .anyMatch(structure ->
                                !structure.getEffectiveFrom()
                                        .isAfter(endDate)
                        );

        if (!validStructureExists) {

            throw new InvalidRequestException(
                    "No active salary structure found for payroll period"
            );
        }

        BigDecimal grossSalary = BigDecimal.ZERO;

        BigDecimal componentDeductions = BigDecimal.ZERO;

        BigDecimal basicSalary = BigDecimal.ZERO;

        // NEW
        List<PayrollItemDataResponseDTO> payrollItems =
                new ArrayList<>();

        for (EmployeeSalaryStructure structure : salaryStructures) {

            SalaryComponent component =
                    salaryComponentRepository
                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    structure.getComponentId(),
                                    requestDTO.getOrganizationId(),
                                    requestDTO.getBranchId()
                            )
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Salary component not found"
                                    )
                            );

            if (component.getComponentType() ==
                    SalaryComponent.SalaryComponentType.EARNING) {

                grossSalary =
                        grossSalary.add(structure.getAmount());

                if (component.getComponentName()
                        .equalsIgnoreCase("Basic Salary")

                        || component.getComponentName()
                        .equalsIgnoreCase("Basic Pay")) {

                    basicSalary =
                            basicSalary.add(
                                    structure.getAmount()
                            );
                }

                payrollItems.add(
                        PayrollItemDataResponseDTO.builder()
                                .componentName(component.getComponentName())
                                .itemType(PayrollItem.PayrollItemType.EARNING)
                                .amount(structure.getAmount())
                                .remarks("Salary earning component")
                                .build()
                );
            }

            if (component.getComponentType() ==
                    SalaryComponent.SalaryComponentType.DEDUCTION) {

                componentDeductions =
                        componentDeductions.add(structure.getAmount());

                payrollItems.add(
                        PayrollItemDataResponseDTO.builder()
                                .componentName(component.getComponentName())
                                .itemType(PayrollItem.PayrollItemType.DEDUCTION)
                                .amount(structure.getAmount())
                                .remarks("Salary deduction component")
                                .build()
                );
            }
        }
//
//        double leaveAttendanceDays =
//                attendances.stream()
//                        .filter(a ->
//                                a.getStatus()
//                                        == Attendance.AttendanceStatusType.ON_LEAVE
//                        )
//                        .count();

        int workingDays = expectedAttendanceDays;

        double lopDays =
                unpaidLeaveDays + effectiveAbsentDays;

        double payableDays = workingDays - lopDays;

        if (payableDays < 0) {
            payableDays = 0;
        }

        if (workingDays <= 0) {
            throw new InvalidRequestException(
                    "No working days found for payroll period"
            );
        }

        BigDecimal perDaySalary =
                grossSalary.divide(
                        BigDecimal.valueOf(workingDays),
                        2,
                        RoundingMode.HALF_UP
                );

        BigDecimal lopDeduction =
                perDaySalary.multiply(BigDecimal.valueOf(lopDays));

        // NEW
        if (lopDeduction.compareTo(BigDecimal.ZERO) > 0) {

            payrollItems.add(
                    PayrollItemDataResponseDTO.builder()
                            .componentName("Loss Of Pay")
                            .itemType(PayrollItem.PayrollItemType.DEDUCTION)
                            .amount(lopDeduction)
                            .remarks("Salary deduction for unpaid leave and absences")
                            .build()
            );
        }

        BigDecimal hourlyRate =
                perDaySalary.divide(
                        STANDARD_WORKING_HOURS_PER_DAY,
                        2,
                        RoundingMode.HALF_UP
                );

        BigDecimal overtimeAmount =
                overtimeHours
                        .multiply(hourlyRate)
                        .multiply(OVERTIME_MULTIPLIER)
                        .setScale(2, RoundingMode.HALF_UP);

        // NEW
        if (overtimeAmount.compareTo(BigDecimal.ZERO) > 0) {

            payrollItems.add(
                    PayrollItemDataResponseDTO.builder()
                            .componentName("Overtime")
                            .itemType(PayrollItem.PayrollItemType.EARNING)
                            .amount(overtimeAmount)
                            .remarks("Overtime payment")
                            .build()
            );
        }

        boolean pfAlreadyExists =
                payrollItems.stream()
                        .anyMatch(item ->
                                item.getComponentName() != null
                                        &&
                                        item.getComponentName()
                                                .equalsIgnoreCase("Provident Fund")
                        );

        BigDecimal pfDeduction =
                basicSalary
                        .multiply(PF_PERCENTAGE)
                        .divide(
                                BigDecimal.valueOf(100),
                                2,
                                RoundingMode.HALF_UP
                        );

        if (!pfAlreadyExists
                && pfDeduction.compareTo(BigDecimal.ZERO) > 0) {

            componentDeductions =
                    componentDeductions.add(pfDeduction);

            payrollItems.add(
                    PayrollItemDataResponseDTO.builder()
                            .componentName("Provident Fund")
                            .itemType(PayrollItem.PayrollItemType.DEDUCTION)
                            .amount(pfDeduction)
                            .remarks("Automatic PF deduction")
                            .build()
            );
        }

        if (componentDeductions.compareTo(BigDecimal.ZERO) < 0) {

            throw new InvalidRequestException(
                    "Invalid deduction amount"
            );
        }

        BigDecimal totalDeductions =
                componentDeductions.add(lopDeduction);

        BigDecimal netSalary =
                grossSalary
                        .subtract(totalDeductions)
                        .add(overtimeAmount)
                        .setScale(
                                2,
                                RoundingMode.HALF_UP

                        );
        grossSalary =
                grossSalary.setScale(
                        2,
                        RoundingMode.HALF_UP
                );

        totalDeductions =
                totalDeductions.setScale(
                        2,
                        RoundingMode.HALF_UP
                );

        return PayrollCalculationResponseDTO.builder()

                .grossSalary(grossSalary)
                .totalDeductions(totalDeductions)
                .netSalary(netSalary)

                .presentDays(BigDecimal.valueOf(presentDays))
                .absentDays(BigDecimal.valueOf(absentDays))
                .paidLeaveDays(BigDecimal.valueOf(paidLeaveDays))
                .unpaidLeaveDays(BigDecimal.valueOf(unpaidLeaveDays))
                .payableDays(BigDecimal.valueOf(payableDays))
                .lopDays(BigDecimal.valueOf(lopDays))

                .lopDeduction(lopDeduction)
                .overtimeHours(overtimeHours)
                .overtimeAmount(overtimeAmount)

                // NEW
                .payrollItems(payrollItems)

                .build();
    }
    private int calculateOverlapDays(
            LocalDate leaveStart,
            LocalDate leaveEnd,
            LocalDate payStart,
            LocalDate payEnd
    ) {

        LocalDate overlapStart =
                leaveStart.isBefore(payStart)
                        ? payStart
                        : leaveStart;

        LocalDate overlapEnd =
                leaveEnd.isAfter(payEnd)
                        ? payEnd
                        : leaveEnd;

        if (overlapStart.isAfter(overlapEnd)) {
            return 0;
        }

        return (int) ChronoUnit.DAYS
                .between(overlapStart, overlapEnd) + 1;
    }

    private boolean isHoliday(
            UUID organizationId,
            UUID branchId,
            LocalDate date
    ) {

        return holidayCalendarRepository
                .existsByHolidayDateAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        date,
                        organizationId,
                        branchId
                );
    }


    private boolean isWeekendOff(
            UUID organizationId,
            UUID branchId,
            LocalDate date
    ) {

        WeekendPolicy policy =
                weekendPolicyRepository
                        .findByOrganizationIdAndBranchIdAndActiveTrueAndDeletedAtIsNull(
                                organizationId,
                                branchId
                        )
                        .orElse(null);

        if (policy == null) {
            return false;
        }

        return switch (date.getDayOfWeek()) {

            case MONDAY -> Boolean.TRUE.equals(policy.getMondayOff());

            case TUESDAY -> Boolean.TRUE.equals(policy.getTuesdayOff());

            case WEDNESDAY -> Boolean.TRUE.equals(policy.getWednesdayOff());

            case THURSDAY -> Boolean.TRUE.equals(policy.getThursdayOff());

            case FRIDAY -> Boolean.TRUE.equals(policy.getFridayOff());

            case SATURDAY -> Boolean.TRUE.equals(policy.getSaturdayOff());

            case SUNDAY -> Boolean.TRUE.equals(policy.getSundayOff());
        };
    }
}
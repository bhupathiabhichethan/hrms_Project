package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.response.HRDashboardResponseDTO;
import com.hrms.hrms_backend.entity.Attendance;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.EmployeeDocument;
import com.hrms.hrms_backend.entity.LeaveRequest;
import com.hrms.hrms_backend.entity.Payroll;
import com.hrms.hrms_backend.entity.ProfileUpdateRequest;
import com.hrms.hrms_backend.repository.AttendanceRegularizationRepository;
import com.hrms.hrms_backend.repository.AttendanceRepository;
import com.hrms.hrms_backend.repository.EmployeeDocumentRepository;
import com.hrms.hrms_backend.repository.EmployeeRepository;
import com.hrms.hrms_backend.repository.LeaveRequestRepository;
import com.hrms.hrms_backend.repository.PayrollRepository;
import com.hrms.hrms_backend.repository.ProfileUpdateRequestRepository;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;
import com.hrms.hrms_backend.service.interfaces.HRDashboardServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HRDashboardServiceImplementation
        implements HRDashboardServiceInterface {

    private final EmployeeRepository employeeRepository;

    private final AttendanceRepository attendanceRepository;

    private final LeaveRequestRepository leaveRequestRepository;

    private final AttendanceRegularizationRepository
            attendanceRegularizationRepository;

    private final PayrollRepository payrollRepository;

    private final ProfileUpdateRequestRepository
            profileUpdateRepository;

    private final EmployeeDocumentRepository
            employeeDocumentRepository;

    private final CurrentUserServiceInterface
            currentUserServiceInterface;

    @Override
    public HRDashboardResponseDTO getDashboard(
            LocalDate date
    ) {

        UUID organizationId =
                currentUserServiceInterface
                        .getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface
                        .getCurrentBranchId();

        List<Employee> employees =
                employeeRepository
                        .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                organizationId,
                                branchId
                        );

        int totalEmployees = employees.size();

        int activeEmployees = (int) employees.stream()
                .filter(employee ->
                        employee.getStatus()
                                == Employee.EmployeeStatus.ACTIVE
                )
                .count();

        List<Attendance> attendanceList =
                attendanceRepository
                        .findByOrganizationIdAndBranchIdAndAttendanceDateAndDeletedAtIsNull(
                                organizationId,
                                branchId,
                                date
                        );

        int presentToday = (int) attendanceList.stream()
                .filter(attendance ->
                        attendance.getStatus()
                                == Attendance.AttendanceStatusType.PRESENT
                )
                .count();

        int absentToday = (int) attendanceList.stream()
                .filter(attendance ->
                        attendance.getStatus()
                                == Attendance.AttendanceStatusType.ABSENT
                )
                .count();

        int onLeaveToday = (int) attendanceList.stream()
                .filter(attendance ->
                        attendance.getStatus()
                                == Attendance.AttendanceStatusType.ON_LEAVE
                )
                .count();

        int pendingLeaveRequests =
                leaveRequestRepository
                        .findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                organizationId,
                                branchId,
                                LeaveRequest.LeaveStatus.APPLIED
                        )
                        .size();

        int pendingRegularizations =
                attendanceRegularizationRepository
                        .findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                organizationId,
                                branchId,
                                com.hrms.hrms_backend.entity
                                        .AttendanceRegularization
                                        .ApprovalStatus.PENDING
                        )
                        .size();

        int pendingProfileUpdates =
                profileUpdateRepository
                        .findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                organizationId,
                                branchId,
                                ProfileUpdateRequest.ApprovalStatus.PENDING
                        )
                        .size();

        int pendingDocumentVerifications =
                employeeDocumentRepository
                        .findByOrganizationIdAndBranchIdAndVerifiedFalseAndDeletedAtIsNull(
                                organizationId,
                                branchId
                        )
                        .size();

        List<Payroll> processedPayrolls =
                payrollRepository
                        .findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                organizationId,
                                branchId,
                                Payroll.PayrollStatus.PROCESSED
                        );

        BigDecimal totalNetPayroll = processedPayrolls.stream()
                .map(Payroll::getNetSalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return HRDashboardResponseDTO.builder()

                .date(date)

                .totalEmployees(totalEmployees)

                .activeEmployees(activeEmployees)

                .presentToday(presentToday)

                .absentToday(absentToday)

                .onLeaveToday(onLeaveToday)

                .pendingLeaveRequests(pendingLeaveRequests)

                .pendingRegularizations(pendingRegularizations)

                .pendingProfileUpdates(pendingProfileUpdates)

                .pendingDocumentVerifications(
                        pendingDocumentVerifications
                )

                .payrollProcessedCount(processedPayrolls.size())

                .totalNetPayroll(totalNetPayroll)

                .build();
    }

}
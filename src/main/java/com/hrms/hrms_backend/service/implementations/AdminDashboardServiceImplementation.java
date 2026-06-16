package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.response.AdminDashboardResponseDTO;
import com.hrms.hrms_backend.entity.AppUser;
import com.hrms.hrms_backend.entity.AttendanceRegularization;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.LeaveRequest;
import com.hrms.hrms_backend.entity.Payroll;
import com.hrms.hrms_backend.entity.ProfileUpdateRequest;
import com.hrms.hrms_backend.repository.AppUserRepository;
import com.hrms.hrms_backend.repository.AttendanceRegularizationRepository;
import com.hrms.hrms_backend.repository.EmployeeDocumentRepository;
import com.hrms.hrms_backend.repository.EmployeeRepository;
import com.hrms.hrms_backend.repository.PayrollRepository;
import com.hrms.hrms_backend.repository.ProfileUpdateRequestRepository;
import com.hrms.hrms_backend.service.interfaces.AdminDashboardServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImplementation
        implements AdminDashboardServiceInterface {

    private final EmployeeRepository employeeRepository;

    private final AppUserRepository appUserRepository;

    private final ProfileUpdateRequestRepository
            profileUpdateRequestRepository;

    private final EmployeeDocumentRepository
            employeeDocumentRepository;

    private final AttendanceRegularizationRepository
            attendanceRegularizationRepository;

    private final PayrollRepository payrollRepository;

    @Override
    public AdminDashboardResponseDTO getAdminDashboard() {

        Long totalEmployees =
                employeeRepository.count();

        Long activeEmployees =
                employeeRepository.findAll()
                        .stream()
                        .filter(employee ->
                                employee.getDeletedAt() == null
                                        &&
                                        employee.getStatus()
                                                == Employee.EmployeeStatus.ACTIVE
                        )
                        .count();

        Long totalUsers =
                appUserRepository.count();

        Long activeUsers =
                appUserRepository.findAll()
                        .stream()
                        .filter(user ->
                                user.getDeletedAt() == null
                                        &&
                                        Boolean.TRUE.equals(user.getActive())
                        )
                        .count();

        Long totalManagers =
                appUserRepository.findAll()
                        .stream()
                        .filter(user ->
                                user.getDeletedAt() == null
                                        &&
                                        user.getRole()
                                                == AppUser.UserRole.MANAGER
                        )
                        .count();

        Long totalHRs =
                appUserRepository.findAll()
                        .stream()
                        .filter(user ->
                                user.getDeletedAt() == null
                                        &&
                                        user.getRole()
                                                == AppUser.UserRole.HR
                        )
                        .count();

        Integer pendingProfileUpdates =
                (int) profileUpdateRequestRepository.findAll()
                        .stream()
                        .filter(request ->
                                request.getDeletedAt() == null
                                        &&
                                        request.getStatus()
                                                == ProfileUpdateRequest
                                                .ApprovalStatus.PENDING
                        )
                        .count();

        Integer pendingDocumentVerifications =
                (int) employeeDocumentRepository.findAll()
                        .stream()
                        .filter(document ->
                                document.getDeletedAt() == null
                                        &&
                                        Boolean.FALSE.equals(
                                                document.getVerified()
                                        )
                        )
                        .count();

        Integer pendingRegularizations =
                (int) attendanceRegularizationRepository.findAll()
                        .stream()
                        .filter(request ->
                                request.getDeletedAt() == null
                                        &&
                                        request.getStatus()
                                                == AttendanceRegularization
                                                .ApprovalStatus.PENDING
                        )
                        .count();

        Long totalPayrollProcessed =
                payrollRepository.findAll()
                        .stream()
                        .filter(payroll ->
                                payroll.getDeletedAt() == null
                                        &&
                                        payroll.getStatus()
                                                == Payroll.PayrollStatus.PROCESSED
                        )
                        .count();

        return AdminDashboardResponseDTO.builder()

                .totalEmployees(totalEmployees)

                .activeEmployees(activeEmployees)

                .totalUsers(totalUsers)

                .activeUsers(activeUsers)

                .totalManagers(totalManagers)

                .totalHRs(totalHRs)

                .pendingProfileUpdates(
                        pendingProfileUpdates
                )

                .pendingDocumentVerifications(
                        pendingDocumentVerifications
                )

                .pendingRegularizations(
                        pendingRegularizations
                )

                .totalPayrollProcessed(
                        totalPayrollProcessed
                )

                .build();
    }
}
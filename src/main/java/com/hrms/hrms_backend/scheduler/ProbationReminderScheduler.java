package com.hrms.hrms_backend.scheduler;

import com.hrms.hrms_backend.dto.request.NotificationRequestDTO;
import com.hrms.hrms_backend.entity.AppUser;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.repository.AppUserRepository;
import com.hrms.hrms_backend.repository.EmployeeRepository;
import com.hrms.hrms_backend.service.interfaces.EmailServiceInterface;
import com.hrms.hrms_backend.service.interfaces.NotificationServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ProbationReminderScheduler {

    private final EmployeeRepository employeeRepository;

    private final AppUserRepository appUserRepository;

    private final NotificationServiceInterface notificationServiceInterface;

    private final EmailServiceInterface emailServiceInterface;

    @Scheduled(cron = "0 0 9 * * ?")
//    @Scheduled(cron = "0 */1 * * * ?")
    public void sendProbationReminders() {

        LocalDate targetDate =
                LocalDate.now().plusDays(7);

        List<Employee> employees =
                employeeRepository
                        .findByProbationEndDateAndDeletedAtIsNull(
                                targetDate
                        );

        if (employees.isEmpty()) {
            return;
        }

        List<AppUser> hrUsers =
                appUserRepository
                        .findByRoleAndActiveTrueAndDeletedAtIsNull(
                                AppUser.UserRole.HR
                        );

        for (Employee employee : employees) {

            for (AppUser hrUser : hrUsers) {

                notificationServiceInterface
                        .createNotification(
                                NotificationRequestDTO.builder()
                                        .organizationId(
                                                employee.getOrganizationId()
                                        )
                                        .branchId(
                                                employee.getBranchId()
                                        )
                                        .employeeId(
                                                hrUser.getEmployeeId()
                                        )
                                        .title(
                                                "Probation Ending Soon"
                                        )
                                        .message(
                                                employee.getFirstName()
                                                        + " "
                                                        + employee.getLastName()
                                                        + " will complete probation on "
                                                        + employee.getProbationEndDate()
                                        )
                                        .createdBy(
                                                hrUser.getEmployeeId()
                                        )
                                        .build()
                        );

                emailServiceInterface
                        .sendProbationEndingReminderEmail(
                                "HR",
                                employee.getFirstName()
                                        + " "
                                        + employee.getLastName(),
                                employee.getEmployeeCode(),
                                employee.getProbationEndDate().toString(),
                                hrUser.getEmail()
                        );
            }
        }
    }
}
package com.hrms.hrms_backend.scheduler;

import com.hrms.hrms_backend.dto.request.NotificationRequestDTO;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.EmployeeDocument;
import com.hrms.hrms_backend.repository.EmployeeDocumentRepository;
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
public class DocumentExpiryReminderScheduler {

    private final EmployeeDocumentRepository employeeDocumentRepository;

    private final EmployeeRepository employeeRepository;

    private final NotificationServiceInterface notificationServiceInterface;

    private final EmailServiceInterface emailServiceInterface;

    @Scheduled(cron = "0 0 9 * * ?")//Every day at 09:00 AM
    public void sendDocumentExpiryReminders() {

        LocalDate today =
                LocalDate.now();

        LocalDate nextThirtyDays =
                today.plusDays(30);

        List<EmployeeDocument> expiringDocuments =
                employeeDocumentRepository
                        .findByExpiryDateBetweenAndIsCurrentTrueAndVerifiedTrueAndDeletedAtIsNull(
                                today,
                                nextThirtyDays
                        );

        for (EmployeeDocument document : expiringDocuments) {

            Employee employee =
                    employeeRepository
                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    document.getEmployeeId(),
                                    document.getOrganizationId(),
                                    document.getBranchId()
                            )
                            .orElse(null);

            if (employee == null) {
                continue;
            }

            notificationServiceInterface.createNotification(
                    NotificationRequestDTO.builder()
                            .organizationId(
                                    employee.getOrganizationId()
                            )
                            .branchId(
                                    employee.getBranchId()
                            )
                            .employeeId(
                                    employee.getReferenceId()
                            )
                            .title(
                                    "Document Expiry Reminder"
                            )
                            .message(
                                    "Your "
                                            + document.getDocumentType().name()
                                            + " document will expire on "
                                            + document.getExpiryDate()
                                            + ". Please upload a renewed document."
                            )
                            .createdBy(
                                    employee.getReferenceId()
                            )
                            .build()
            );

            String employeeName =
                    employee.getFirstName()
                            + (
                            employee.getLastName() != null
                                    ? " " + employee.getLastName()
                                    : ""
                    );

            emailServiceInterface
                    .sendDocumentExpiryReminderEmail(
                            employee.getEmail(),
                            employeeName,
                            document.getDocumentType().name(),
                            document.getExpiryDate().toString()
                    );
        }
    }
}
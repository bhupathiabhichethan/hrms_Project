package com.hrms.hrms_backend.scheduler;

import com.hrms.hrms_backend.dto.request.PayrollProcessRequestDTO;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.PayCycle;
import com.hrms.hrms_backend.repository.EmployeeRepository;
import com.hrms.hrms_backend.repository.PayCycleRepository;
import com.hrms.hrms_backend.service.interfaces.PayrollServiceInterface;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class PayrollScheduler {

    private final PayrollServiceInterface payrollServiceInterface;

    private final EmployeeRepository employeeRepository;

    private final PayCycleRepository payCycleRepository;

    // Every month at 1 AM on 1st day
    @Scheduled(cron = "0 0 1 1 * ?")
    public void processMonthlyPayroll() {

        log.info("Starting automatic payroll scheduler");

        List<PayCycle> payCycles =
                payCycleRepository.findAll()
                        .stream()
                        .filter(payCycle ->
                                payCycle.getDeletedAt() == null
                        )
                        .toList();

        for (PayCycle payCycle : payCycles) {

            List<Employee> employees =
                    employeeRepository
                            .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    payCycle.getOrganizationId(),
                                    payCycle.getBranchId()
                            );

            LocalDate payPeriodStart =
                    LocalDate.now()
                            .minusMonths(1)
                            .withDayOfMonth(payCycle.getStartDay());

            LocalDate payPeriodEnd =
                    LocalDate.now()
                            .minusMonths(1)
                            .withDayOfMonth(payCycle.getEndDay());

            for (Employee employee : employees) {

                try {

                    PayrollProcessRequestDTO requestDTO =
                            PayrollProcessRequestDTO.builder()

                                    .organizationId(
                                            employee.getOrganizationId()
                                    )

                                    .branchId(
                                            employee.getBranchId()
                                    )

                                    .employeeId(
                                            employee.getReferenceId()
                                    )

                                    .payCycleId(
                                            payCycle.getReferenceId()
                                    )

                                    .payPeriodStart(payPeriodStart)

                                    .payPeriodEnd(payPeriodEnd)

                                    .isOffCycle(false)

                                    // SYSTEM USER
                                    .createdBy(UUID.fromString(
                                            "00000000-0000-0000-0000-000000000001"
                                    ))

                                    .build();

                    payrollServiceInterface.processPayroll(requestDTO);

                    log.info(
                            "Payroll processed for employee {}",
                            employee.getReferenceId()
                    );

                } catch (Exception ex) {

                    log.error(
                            "Payroll processing failed for employee {} : {}",
                            employee.getReferenceId(),
                            ex.getMessage()
                    );
                }
            }
        }

        log.info("Automatic payroll scheduler completed");
    }
}
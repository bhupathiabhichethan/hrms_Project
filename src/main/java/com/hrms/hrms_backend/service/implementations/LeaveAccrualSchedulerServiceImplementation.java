package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.service.interfaces.LeaveBalanceServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LeaveAccrualSchedulerServiceImplementation {

    private final LeaveBalanceServiceInterface leaveBalanceServiceInterface;

    /**
     * Runs every month on 1st day at 12 AM
     */
    @Scheduled(cron = "0 0 0 1 * *")
    public void autoCreditLeaves() {

        leaveBalanceServiceInterface.autoCreditMonthlyLeaves();

        System.out.println(
                "Monthly leave auto-credit completed successfully"
        );
    }


    /**
     * Runs every year on Jan 1st at 1 AM
     */
    @Scheduled(cron = "0 0 1 1 1 *")
    public void processCarryForward() {

        leaveBalanceServiceInterface.processYearEndCarryForward();

        System.out.println(
                "Year-end carry forward completed successfully"
        );
    }
}
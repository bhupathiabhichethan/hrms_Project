package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.AttendanceAutoProcessRequestDTO;
import com.hrms.hrms_backend.service.interfaces.AttendanceServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AttendanceScheduler {

    private final AttendanceServiceInterface attendanceServiceInterface;

    @Value("${hrms.scheduler.organization-id}")
    private UUID organizationId;

    @Value("${hrms.scheduler.branch-id}")
    private UUID branchId;

    /**
     * Runs every day at 11:59 PM
     */
    @Scheduled(cron = "0 59 23 * * *")
    public void autoProcessAttendance() {

        AttendanceAutoProcessRequestDTO requestDTO =
                AttendanceAutoProcessRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .attendanceDate(LocalDate.now())
//                        .createdBy(null)
                        .build();

        attendanceServiceInterface.autoProcessAttendance(requestDTO);

        System.out.println(
                "Attendance auto-processing completed for date: "
                        + LocalDate.now()
        );
    }
}
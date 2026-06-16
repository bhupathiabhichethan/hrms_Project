package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.AttendanceRawLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AttendanceRawLogRepository
        extends JpaRepository<AttendanceRawLog, UUID> {

    List<AttendanceRawLog>
    findByEmployeeIdAndLogTimeBetweenAndDeletedAtIsNull(
            UUID employeeId,
            LocalDateTime startTime,
            LocalDateTime endTime
    );



    List<AttendanceRawLog>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<AttendanceRawLog>
    findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );




}
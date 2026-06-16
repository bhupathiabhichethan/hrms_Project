package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AttendanceRepository extends JpaRepository<Attendance, UUID>,
        JpaSpecificationExecutor<Attendance> {

    Optional<Attendance>
    findByEmployeeIdAndAttendanceDateAndDeletedAtIsNull(
            UUID employeeId,
            LocalDate attendanceDate
    );

    Optional<Attendance>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    Optional<Attendance>
    findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    List<Attendance>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<Attendance>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByAttendanceDateDesc(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );
    List<Attendance>
    findByOrganizationIdAndBranchIdAndAttendanceDateAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            LocalDate attendanceDate
    );

    // ================= PAYROLL INTEGRATION =================
    // Used by payroll engine to fetch attendance records of an employee
    // within the pay cycle date range.
    List<Attendance>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndAttendanceDateBetweenAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId,
            LocalDate startDate,
            LocalDate endDate
    );

    boolean existsByEmployeeIdAndAttendanceDateAndDeletedAtIsNull(
            UUID employeeId,
            LocalDate attendanceDate
    );

    //ESS purpose
    List<Attendance> findByEmployeeIdAndDeletedAtIsNullOrderByAttendanceDateDesc(UUID employeeId);

    //Manager can see his team members attendance
    List<Attendance> findByEmployeeIdInAndDeletedAtIsNullOrderByAttendanceDateDesc(
            List<UUID> employeeIds
    );



}
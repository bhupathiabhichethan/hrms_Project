package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.WorkSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkScheduleRepository extends JpaRepository<WorkSchedule, UUID> {

    Optional<WorkSchedule>
    findFirstByEmployeeIdAndEffectiveFromLessThanEqualAndDeletedAtIsNullOrderByEffectiveFromDesc(
            UUID employeeId,
            LocalDate date
    );

    List<WorkSchedule>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    Optional<WorkSchedule>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    Optional<WorkSchedule>
    findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    List<WorkSchedule>
    findByEmployeeIdAndDeletedAtIsNull(UUID employeeId);
}
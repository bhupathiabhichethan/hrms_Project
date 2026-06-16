package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.AttendanceRegularization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttendanceRegularizationRepository
        extends JpaRepository<AttendanceRegularization, UUID> {

    Optional<AttendanceRegularization>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    Optional<AttendanceRegularization>
    findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    List<AttendanceRegularization>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<AttendanceRegularization>
    findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            AttendanceRegularization.ApprovalStatus status
    );

    List<AttendanceRegularization>
    findByEmployeeIdInAndStatusAndDeletedAtIsNull(
            List<UUID> employeeIds,
            AttendanceRegularization.ApprovalStatus status
    );
}
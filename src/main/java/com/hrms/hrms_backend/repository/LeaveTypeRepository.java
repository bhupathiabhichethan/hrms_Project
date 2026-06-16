package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LeaveTypeRepository extends JpaRepository<LeaveType, UUID> {

    boolean existsByBranchIdAndLeaveNameIgnoreCaseAndDeletedAtIsNull(
            UUID branchId,
            String leaveName
    );

    boolean existsByBranchIdAndLeaveCodeIgnoreCaseAndDeletedAtIsNull(
            UUID branchId,
            String leaveCode
    );

    Optional<LeaveType> findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<LeaveType> findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<LeaveType> findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );
}
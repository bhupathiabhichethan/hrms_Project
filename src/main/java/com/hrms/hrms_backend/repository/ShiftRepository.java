package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Shift;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShiftRepository extends JpaRepository<Shift, UUID> {

    boolean existsByBranchIdAndShiftNameIgnoreCaseAndDeletedAtIsNull(
            UUID branchId,
            String shiftName
    );

    Optional<Shift>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    Optional<Shift>
    findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    List<Shift>
    findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );
}
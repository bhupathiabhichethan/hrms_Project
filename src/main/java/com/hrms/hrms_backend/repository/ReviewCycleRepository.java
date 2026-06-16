package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.ReviewCycle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReviewCycleRepository extends JpaRepository<ReviewCycle, UUID> {

    Optional<ReviewCycle> findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<ReviewCycle> findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<ReviewCycle> findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );

    Optional<ReviewCycle>
    findByCycleNameAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            String cycleName,
            UUID organizationId,
            UUID branchId
    );
}
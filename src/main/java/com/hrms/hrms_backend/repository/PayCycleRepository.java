package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.PayCycle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PayCycleRepository extends JpaRepository<PayCycle, UUID> {

    boolean existsByBranchIdAndCycleNameIgnoreCaseAndDeletedAtIsNull(
            UUID branchId,
            String cycleName
    );

    Optional<PayCycle> findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<PayCycle>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<PayCycle>
    findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );
}
package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.WeekendPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WeekendPolicyRepository
        extends JpaRepository<WeekendPolicy, UUID> {

    boolean existsByBranchIdAndPolicyNameIgnoreCaseAndDeletedAtIsNull(
            UUID branchId,
            String policyName
    );

    Optional<WeekendPolicy>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    Optional<WeekendPolicy>
    findByOrganizationIdAndBranchIdAndActiveTrueAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );

    List<WeekendPolicy>
    findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );
}
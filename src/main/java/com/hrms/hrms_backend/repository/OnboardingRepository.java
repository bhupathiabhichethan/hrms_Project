package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Onboarding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OnboardingRepository extends JpaRepository<Onboarding, UUID> {

    boolean existsByApplicationIdAndDeletedAtIsNull(UUID applicationId);

    Optional<Onboarding> findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<Onboarding> findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<Onboarding> findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );
    long countByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );

    long countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            String status
    );
}
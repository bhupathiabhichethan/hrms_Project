package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.OnboardingTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OnboardingTaskRepository extends JpaRepository<OnboardingTask, UUID> {

    Optional<OnboardingTask> findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<OnboardingTask> findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<OnboardingTask> findAllByOnboardingIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID onboardingId,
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

    long countByOrganizationIdAndBranchIdAndStatusAndDueDateBeforeAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            String status,
            LocalDate date
    );
}
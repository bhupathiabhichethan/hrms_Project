package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.JobPosting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobPostingRepository extends JpaRepository<JobPosting, UUID> {

    boolean existsByBranchIdAndTitleIgnoreCaseAndDeletedAtIsNull(
            UUID branchId,
            String title
    );

    Optional<JobPosting> findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<JobPosting>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<JobPosting>
    findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );
    long countByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );
}
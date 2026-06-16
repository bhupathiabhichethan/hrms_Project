package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JobRepository
        extends JpaRepository<Job, UUID> {

    boolean existsByOrganizationIdAndBranchIdAndJobCodeAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            String jobCode
    );

    boolean existsByOrganizationIdAndBranchIdAndJobTitleIgnoreCaseAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            String jobTitle
    );

    Optional<Job>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    Page<Job>
    findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            Pageable pageable
    );

    Page<Job>
    findByOrganizationIdAndBranchIdAndDeletedAtIsNullAndJobTitleContainingIgnoreCaseOrJobCodeContainingIgnoreCase(
            UUID organizationId,
            UUID branchId,
            String jobTitle,
            String jobCode,
            Pageable pageable
    );
}
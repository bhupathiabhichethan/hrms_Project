package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApplicationRepository extends JpaRepository<Application, UUID> {

    boolean existsByCandidateIdAndJobPostingIdAndDeletedAtIsNull(
            UUID candidateId,
            UUID jobPostingId
    );

    Optional<Application> findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<Application>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<Application>
    findByCandidateIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID candidateId,
            UUID organizationId,
            UUID branchId
    );

    List<Application>
    findByJobPostingIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID jobPostingId,
            UUID organizationId,
            UUID branchId
    );

    List<Application>
    findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            Application.ApplicationStatus status
    );

    long countByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );

    long countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            Application.ApplicationStatus status
    );
}
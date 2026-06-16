package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CandidateRepository extends JpaRepository<Candidate, UUID> {

    boolean existsByBranchIdAndEmailIgnoreCaseAndDeletedAtIsNull(
            UUID branchId,
            String email
    );

    Optional<Candidate> findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<Candidate>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<Candidate>
    findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );

    long countByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );
}
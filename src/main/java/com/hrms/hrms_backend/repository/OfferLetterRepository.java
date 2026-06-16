package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.OfferLetter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OfferLetterRepository extends JpaRepository<OfferLetter, UUID> {

    boolean existsByApplicationIdAndDeletedAtIsNull(UUID applicationId);

    Optional<OfferLetter> findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<OfferLetter>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    Optional<OfferLetter>
    findByApplicationIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID applicationId,
            UUID organizationId,
            UUID branchId
    );

    List<OfferLetter>
    findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            OfferLetter.OfferStatus status
    );

    long countByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );
    long countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            OfferLetter.OfferStatus status
    );
}
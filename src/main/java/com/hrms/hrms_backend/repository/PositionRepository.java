package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Position;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PositionRepository
        extends JpaRepository<Position, UUID> {

    boolean existsByOrganizationIdAndBranchIdAndPositionCodeAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            String positionCode
    );

    boolean existsByOrganizationIdAndBranchIdAndPositionTitleIgnoreCaseAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            String positionTitle
    );

    Optional<Position>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    Optional<Position>
    findByReferenceIdAndDeletedAtIsNull(
            UUID referenceId
    );

    Page<Position>
    findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            Pageable pageable
    );

    Page<Position>
    findByOrganizationIdAndBranchIdAndDeletedAtIsNullAndPositionTitleContainingIgnoreCaseOrPositionCodeContainingIgnoreCase(
            UUID organizationId,
            UUID branchId,
            String positionTitle,
            String positionCode,
            Pageable pageable
    );
}
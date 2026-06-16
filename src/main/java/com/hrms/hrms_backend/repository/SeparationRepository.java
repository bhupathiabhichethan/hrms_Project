package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.SeparationRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SeparationRepository extends JpaRepository<SeparationRequest, UUID> {

    List<SeparationRequest> findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<SeparationRequest> findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID organizationId,
            UUID branchId,
            SeparationRequest.SeparationStatus status
    );

    List<SeparationRequest> findByManagerIdAndOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID managerId,
            UUID organizationId,
            UUID branchId,
            SeparationRequest.SeparationStatus status
    );

    Optional<SeparationRequest> findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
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
            SeparationRequest.SeparationStatus status
    );
    Optional<SeparationRequest>
    findFirstByEmployeeIdAndStatusInAndDeletedAtIsNull(
            UUID employeeId,
            List<SeparationRequest.SeparationStatus> statuses
    );
}
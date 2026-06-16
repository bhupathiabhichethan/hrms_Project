package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.ProfileUpdateRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProfileUpdateRequestRepository
        extends JpaRepository<ProfileUpdateRequest, UUID> {

    List<ProfileUpdateRequest>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<ProfileUpdateRequest>
    findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID organizationId,
            UUID branchId,
            ProfileUpdateRequest.ApprovalStatus status
    );

    Optional<ProfileUpdateRequest>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<ProfileUpdateRequest>
    findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            ProfileUpdateRequest.ApprovalStatus status
    );
    boolean existsByEmployeeIdAndOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId,
            ProfileUpdateRequest.ApprovalStatus status
    );
}
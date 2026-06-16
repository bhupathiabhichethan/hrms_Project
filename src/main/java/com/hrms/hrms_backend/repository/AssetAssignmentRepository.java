package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Asset;
import com.hrms.hrms_backend.entity.AssetAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssetAssignmentRepository extends JpaRepository<AssetAssignment, UUID> {

    List<AssetAssignment> findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<AssetAssignment> findByAssetIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID assetId,
            UUID organizationId,
            UUID branchId
    );

    Optional<AssetAssignment> findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    Optional<AssetAssignment> findByAssetIdAndStatusAndDeletedAtIsNull(
            UUID assetId,
            Asset.AssetStatus status
    );

    List<AssetAssignment>
    findByEmployeeIdInAndDeletedAtIsNullOrderByCreatedAtDesc(
            List<UUID> employeeIds
    );
}
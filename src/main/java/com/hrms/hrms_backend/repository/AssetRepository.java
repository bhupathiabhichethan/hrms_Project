package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Asset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssetRepository extends JpaRepository<Asset, UUID> {

    boolean existsByAssetCodeAndDeletedAtIsNull(String assetCode);

    List<Asset> findByOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID organizationId,
            UUID branchId
    );

    List<Asset> findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID organizationId,
            UUID branchId,
            Asset.AssetStatus status
    );

    Optional<Asset> findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );
}
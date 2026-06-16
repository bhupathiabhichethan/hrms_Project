package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.AssetReturnRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssetReturnRequestRepository
        extends JpaRepository<AssetReturnRequest, UUID> {

    Optional<AssetReturnRequest>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<AssetReturnRequest>
    findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );

    List<AssetReturnRequest>
    findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<AssetReturnRequest>
    findAllByStatusAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            AssetReturnRequest.ReturnRequestStatus status,
            UUID organizationId,
            UUID branchId
    );

    List<AssetReturnRequest>
    findAllByEmployeeIdInAndStatusAndDeletedAtIsNull(
            List<UUID> employeeIds,
            AssetReturnRequest.ReturnRequestStatus status
    );
}
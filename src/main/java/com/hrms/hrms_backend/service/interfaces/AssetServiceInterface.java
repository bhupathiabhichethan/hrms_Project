package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.AssetAssignmentResponseDTO;
import com.hrms.hrms_backend.dto.response.AssetDashboardResponseDTO;
import com.hrms.hrms_backend.dto.response.AssetResponseDTO;
import com.hrms.hrms_backend.dto.response.AssetReturnRequestResponseDTO;
import com.hrms.hrms_backend.entity.Asset;

import java.util.List;
import java.util.UUID;

public interface AssetServiceInterface {

    List<AssetResponseDTO> createAssets(
            List<AssetRequestDTO> dtos
    );

    List<AssetResponseDTO> getAssets(UUID organizationId, UUID branchId);

    List<AssetResponseDTO> getAssetsByStatus(
            UUID organizationId,
            UUID branchId,
            Asset.AssetStatus status
    );

    List<AssetAssignmentResponseDTO> assignAssets(
            List<AssetAssignmentRequestDTO> requestDTOs
    );

    AssetAssignmentResponseDTO returnAsset(
            UUID assignmentId,
            UUID organizationId,
            UUID branchId,
            AssetReturnRequestDTO requestDTO
    );

    List<AssetAssignmentResponseDTO> getEmployeeAssetAssignments(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    AssetDashboardResponseDTO getAssetDashboard(
            UUID organizationId,
            UUID branchId
    );

    AssetReturnRequestResponseDTO createReturnRequest(
            AssetReturnRequestCreateDTO dto
    );

    List<AssetReturnRequestResponseDTO> getReturnRequests(
            UUID organizationId,
            UUID branchId
    );

    List<AssetReturnRequestResponseDTO> getEmployeeReturnRequests(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<AssetReturnRequestResponseDTO> getPendingReturnRequests(
            UUID organizationId,
            UUID branchId
    );

    AssetReturnRequestResponseDTO approveReturnRequest(
            UUID requestId,
            UUID organizationId,
            UUID branchId,
            AssetReturnRequestApprovalDTO dto
    );

    AssetReturnRequestResponseDTO rejectReturnRequest(
            UUID requestId,
            UUID organizationId,
            UUID branchId,
            AssetReturnRequestApprovalDTO dto
    );

    AssetAssignmentResponseDTO completeReturnRequest(
            UUID requestId,
            UUID organizationId,
            UUID branchId,
            AssetReturnRequestDTO dto
    );
//    AssetReturnRequestResponseDTO createMyAssetReturnRequest(
//            AssetReturnRequestCreateDTO dto
//    );
//
//    List<AssetReturnRequestResponseDTO>
//    getMyAssetReturnRequests();
}
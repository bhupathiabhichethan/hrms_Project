package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.AssetAssignmentRequestDTO;
import com.hrms.hrms_backend.dto.request.AssetRequestDTO;
import com.hrms.hrms_backend.dto.request.AssetReturnRequestDTO;
import com.hrms.hrms_backend.dto.response.AssetAssignmentResponseDTO;
import com.hrms.hrms_backend.dto.response.AssetDashboardResponseDTO;
import com.hrms.hrms_backend.dto.response.AssetResponseDTO;
import com.hrms.hrms_backend.entity.Asset;
import com.hrms.hrms_backend.service.interfaces.AssetServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import com.hrms.hrms_backend.dto.request.AssetReturnRequestCreateDTO;
import com.hrms.hrms_backend.dto.request.AssetReturnRequestApprovalDTO;
import com.hrms.hrms_backend.dto.response.AssetReturnRequestResponseDTO;

@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('HR','ADMIN')")
public class AssetController {

    private final AssetServiceInterface assetServiceInterface;

    @PostMapping
    public List<AssetResponseDTO> createAssets(
            @RequestBody List<AssetRequestDTO> dtos
    ) {
        return assetServiceInterface.createAssets(dtos);
    }

    @GetMapping
    public List<AssetResponseDTO> getAssets(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return assetServiceInterface.getAssets(
                organizationId,
                branchId
        );
    }

    @GetMapping("/status/{status}")
    public List<AssetResponseDTO> getAssetsByStatus(
            @PathVariable Asset.AssetStatus status,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return assetServiceInterface.getAssetsByStatus(
                organizationId,
                branchId,
                status
        );
    }

    @PostMapping("/assign")
    public List<AssetAssignmentResponseDTO> assignAssets(
            @RequestBody List<AssetAssignmentRequestDTO> requestDTOs
    ) {
        return assetServiceInterface.assignAssets(requestDTOs);
    }

    @PutMapping("/assignments/{assignmentId}/return")
    public AssetAssignmentResponseDTO returnAsset(
            @PathVariable UUID assignmentId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody AssetReturnRequestDTO requestDTO
    ) {
        return assetServiceInterface.returnAsset(
                assignmentId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @GetMapping("/employee/{employeeId}")
    public List<AssetAssignmentResponseDTO> getEmployeeAssetAssignments(
            @PathVariable UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return assetServiceInterface.getEmployeeAssetAssignments(
                employeeId,
                organizationId,
                branchId
        );
    }

    @GetMapping("/dashboard")
    public AssetDashboardResponseDTO getAssetDashboard(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {

        return assetServiceInterface.getAssetDashboard(
                organizationId,
                branchId
        );
    }

    @PostMapping("/return-requests")
    public AssetReturnRequestResponseDTO createReturnRequest(
            @RequestBody AssetReturnRequestCreateDTO dto
    ) {

        return assetServiceInterface.createReturnRequest(dto);
    }
    @GetMapping("/return-requests")
    public List<AssetReturnRequestResponseDTO> getReturnRequests(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {

        return assetServiceInterface.getReturnRequests(
                organizationId,
                branchId
        );
    }
    @GetMapping("/return-requests/pending")
    public List<AssetReturnRequestResponseDTO>
    getPendingReturnRequests(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {

        return assetServiceInterface.getPendingReturnRequests(
                organizationId,
                branchId
        );
    }
    @PutMapping("/return-requests/{requestId}/approve")
    public AssetReturnRequestResponseDTO approveReturnRequest(
            @PathVariable UUID requestId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody AssetReturnRequestApprovalDTO dto
    ) {

        return assetServiceInterface.approveReturnRequest(
                requestId,
                organizationId,
                branchId,
                dto
        );
    }
    @PutMapping("/return-requests/{requestId}/reject")
    public AssetReturnRequestResponseDTO rejectReturnRequest(
            @PathVariable UUID requestId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody AssetReturnRequestApprovalDTO dto
    ) {

        return assetServiceInterface.rejectReturnRequest(
                requestId,
                organizationId,
                branchId,
                dto
        );
    }
    @PutMapping("/return-requests/{requestId}/complete")
    public AssetAssignmentResponseDTO completeReturnRequest(
            @PathVariable UUID requestId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody AssetReturnRequestDTO dto
    ) {

        return assetServiceInterface.completeReturnRequest(
                requestId,
                organizationId,
                branchId,
                dto
        );
    }
}
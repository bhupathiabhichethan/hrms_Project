package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.SeparationClearanceRequestDTO;
import com.hrms.hrms_backend.dto.request.SeparationRequestDTO;
import com.hrms.hrms_backend.dto.request.SeparationReviewRequestDTO;
import com.hrms.hrms_backend.dto.response.SeparationDashboardResponseDTO;
import com.hrms.hrms_backend.dto.response.SeparationResponseDTO;

import java.util.List;
import java.util.UUID;

public interface SeparationServiceInterface {

    SeparationResponseDTO createMySeparationRequest(SeparationRequestDTO requestDTO);

    List<SeparationResponseDTO> getMySeparationRequests();

    List<SeparationResponseDTO> getPendingManagerSeparationRequests();

    SeparationResponseDTO managerApproveSeparation(
            UUID requestId,
            SeparationReviewRequestDTO requestDTO
    );

    SeparationResponseDTO managerRejectSeparation(
            UUID requestId,
            SeparationReviewRequestDTO requestDTO
    );

    List<SeparationResponseDTO> getPendingHrSeparationRequests(
            UUID organizationId,
            UUID branchId
    );

    SeparationResponseDTO hrApproveSeparation(
            UUID requestId,
            UUID organizationId,
            UUID branchId,
            SeparationReviewRequestDTO requestDTO
    );

    SeparationResponseDTO hrRejectSeparation(
            UUID requestId,
            UUID organizationId,
            UUID branchId,
            SeparationReviewRequestDTO requestDTO
    );

    SeparationResponseDTO updateClearance(
            UUID requestId,
            UUID organizationId,
            UUID branchId,
            SeparationClearanceRequestDTO requestDTO
    );

    SeparationResponseDTO completeExit(
            UUID requestId,
            UUID organizationId,
            UUID branchId
    );
    SeparationDashboardResponseDTO getDashboard(
            UUID organizationId,
            UUID branchId
    );
}
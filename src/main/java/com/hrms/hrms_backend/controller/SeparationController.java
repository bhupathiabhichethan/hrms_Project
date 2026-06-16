package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.SeparationClearanceRequestDTO;
import com.hrms.hrms_backend.dto.request.SeparationReviewRequestDTO;
import com.hrms.hrms_backend.dto.response.SeparationDashboardResponseDTO;
import com.hrms.hrms_backend.dto.response.SeparationResponseDTO;
import com.hrms.hrms_backend.service.interfaces.SeparationServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/separations")
@RequiredArgsConstructor
public class SeparationController {

    private final SeparationServiceInterface separationServiceInterface;

    @GetMapping("/manager/pending")
    @PreAuthorize("hasAnyRole('MANAGER','HR','ADMIN')")
    public List<SeparationResponseDTO> getPendingManagerSeparationRequests() {
        return separationServiceInterface.getPendingManagerSeparationRequests();
    }

    @PutMapping("/manager/{requestId}/approve")
    @PreAuthorize("hasAnyRole('MANAGER','HR','ADMIN')")
    public SeparationResponseDTO managerApproveSeparation(
            @PathVariable UUID requestId,
            @RequestBody SeparationReviewRequestDTO requestDTO
    ) {
        return separationServiceInterface.managerApproveSeparation(
                requestId,
                requestDTO
        );
    }

    @PutMapping("/manager/{requestId}/reject")
    @PreAuthorize("hasAnyRole('MANAGER','HR','ADMIN')")
    public SeparationResponseDTO managerRejectSeparation(
            @PathVariable UUID requestId,
            @RequestBody SeparationReviewRequestDTO requestDTO
    ) {
        return separationServiceInterface.managerRejectSeparation(
                requestId,
                requestDTO
        );
    }

    @GetMapping("/hr/pending")
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    public List<SeparationResponseDTO> getPendingHrSeparationRequests(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return separationServiceInterface.getPendingHrSeparationRequests(
                organizationId,
                branchId
        );
    }

    @PutMapping("/hr/{requestId}/approve")
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    public SeparationResponseDTO hrApproveSeparation(
            @PathVariable UUID requestId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody SeparationReviewRequestDTO requestDTO
    ) {
        return separationServiceInterface.hrApproveSeparation(
                requestId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @PutMapping("/hr/{requestId}/reject")
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    public SeparationResponseDTO hrRejectSeparation(
            @PathVariable UUID requestId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody SeparationReviewRequestDTO requestDTO
    ) {
        return separationServiceInterface.hrRejectSeparation(
                requestId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @PutMapping("/hr/{requestId}/clearance")
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    public SeparationResponseDTO updateClearance(
            @PathVariable UUID requestId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody SeparationClearanceRequestDTO requestDTO
    ) {
        return separationServiceInterface.updateClearance(
                requestId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @PutMapping("/hr/{requestId}/complete-exit")
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    public SeparationResponseDTO completeExit(
            @PathVariable UUID requestId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return separationServiceInterface.completeExit(
                requestId,
                organizationId,
                branchId
        );
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    public SeparationDashboardResponseDTO getDashboard(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {

        return separationServiceInterface.getDashboard(
                organizationId,
                branchId
        );
    }
}
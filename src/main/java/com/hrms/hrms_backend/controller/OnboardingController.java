package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.service.interfaces.OnboardingServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/onboarding")
@RequiredArgsConstructor
public class OnboardingController {

    private final OnboardingServiceInterface onboardingService;

    @PostMapping
    public List<OnboardingResponseDTO> createOnboardings(
            @RequestBody List<OnboardingCreateRequestDTO> requestDTOs
    ) {
        return onboardingService.createOnboardings(requestDTOs);
    }

    @GetMapping("/{onboardingId}")
    public OnboardingResponseDTO getOnboardingById(
            @PathVariable UUID onboardingId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return onboardingService.getOnboardingById(onboardingId, organizationId, branchId);
    }

    @GetMapping
    public List<OnboardingResponseDTO> getAllOnboardings(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return onboardingService.getAllOnboardings(organizationId, branchId);
    }

    @PutMapping("/{onboardingId}/status")
    public OnboardingResponseDTO updateOnboardingStatus(
            @PathVariable UUID onboardingId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody OnboardingStatusUpdateRequestDTO dto
    ) {
        return onboardingService.updateOnboardingStatus(
                onboardingId,
                organizationId,
                branchId,
                dto
        );
    }

    @PutMapping("/{onboardingId}/link-employee/{employeeId}")
    public OnboardingResponseDTO linkEmployeeToOnboarding(
            @PathVariable UUID onboardingId,
            @PathVariable UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return onboardingService.linkEmployeeToOnboarding(
                onboardingId,
                employeeId,
                organizationId,
                branchId
        );
    }

    @PostMapping("/tasks")
    public List<OnboardingTaskResponseDTO> createOnboardingTasks(
            @RequestBody List<OnboardingTaskCreateRequestDTO> requestDTOs
    ) {
        return onboardingService.createOnboardingTasks(requestDTOs);
    }

    @GetMapping("/{onboardingId}/tasks")
    public List<OnboardingTaskResponseDTO> getTasksByOnboardingId(
            @PathVariable UUID onboardingId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return onboardingService.getTasksByOnboardingId(
                onboardingId,
                organizationId,
                branchId
        );
    }

    @PutMapping("/tasks/{taskId}/status")
    public OnboardingTaskResponseDTO updateOnboardingTaskStatus(
            @PathVariable UUID taskId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody OnboardingTaskStatusUpdateRequestDTO dto
    ) {
        return onboardingService.updateOnboardingTaskStatus(
                taskId,
                organizationId,
                branchId,
                dto
        );
    }

    @GetMapping("/dashboard")
    public OnboardingDashboardResponseDTO getDashboard(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {

        return onboardingService.getDashboard(
                organizationId,
                branchId
        );
    }

    @PutMapping("/tasks/status/bulk")
    public List<OnboardingTaskResponseDTO> bulkUpdateOnboardingTaskStatus(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody List<OnboardingTaskBulkStatusUpdateRequestDTO> requestDTOs
    ) {

        return onboardingService.bulkUpdateOnboardingTaskStatus(
                organizationId,
                branchId,
                requestDTOs
        );
    }
}
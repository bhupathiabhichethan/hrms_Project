package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;

import java.util.List;
import java.util.UUID;

public interface OnboardingServiceInterface {

    List<OnboardingResponseDTO> createOnboardings(
            List<OnboardingCreateRequestDTO> requestDTOs
    );

    OnboardingResponseDTO getOnboardingById(
            UUID onboardingId,
            UUID organizationId,
            UUID branchId
    );

    List<OnboardingResponseDTO> getAllOnboardings(
            UUID organizationId,
            UUID branchId
    );

    OnboardingResponseDTO updateOnboardingStatus(
            UUID onboardingId,
            UUID organizationId,
            UUID branchId,
            OnboardingStatusUpdateRequestDTO dto
    );

    OnboardingResponseDTO linkEmployeeToOnboarding(
            UUID onboardingId,
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<OnboardingTaskResponseDTO> createOnboardingTasks(
            List<OnboardingTaskCreateRequestDTO> requestDTOs
    );

    List<OnboardingTaskResponseDTO> getTasksByOnboardingId(
            UUID onboardingId,
            UUID organizationId,
            UUID branchId
    );

    OnboardingTaskResponseDTO updateOnboardingTaskStatus(
            UUID taskId,
            UUID organizationId,
            UUID branchId,
            OnboardingTaskStatusUpdateRequestDTO dto
    );
    OnboardingDashboardResponseDTO getDashboard(
            UUID organizationId,
            UUID branchId
    );
    List<OnboardingTaskResponseDTO> bulkUpdateOnboardingTaskStatus(
            UUID organizationId,
            UUID branchId,
            List<OnboardingTaskBulkStatusUpdateRequestDTO> requestDTOs
    );
}
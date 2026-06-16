package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.WeekendPolicyRequestDTO;
import com.hrms.hrms_backend.dto.response.WeekendPolicyResponseDTO;

import java.util.List;
import java.util.UUID;

public interface WeekendPolicyServiceInterface {

    List<WeekendPolicyResponseDTO> createWeekendPolicies(
            List<WeekendPolicyRequestDTO> requestDTOs
    );

    List<WeekendPolicyResponseDTO> getWeekendPolicies(
            UUID organizationId,
            UUID branchId
    );
}
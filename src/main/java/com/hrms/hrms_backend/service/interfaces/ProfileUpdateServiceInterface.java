package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.ProfileUpdateRequestDTO;
import com.hrms.hrms_backend.dto.request.ProfileUpdateReviewRequestDTO;
import com.hrms.hrms_backend.dto.response.ProfileUpdateResponseDTO;

import java.util.List;
import java.util.UUID;

public interface ProfileUpdateServiceInterface {

    ProfileUpdateResponseDTO createMyProfileUpdateRequest(
            ProfileUpdateRequestDTO requestDTO
    );

    List<ProfileUpdateResponseDTO> getMyProfileUpdateRequests();

    List<ProfileUpdateResponseDTO>
    getPendingProfileUpdateRequests();

    ProfileUpdateResponseDTO approveProfileUpdateRequest(
            UUID requestId,
            ProfileUpdateReviewRequestDTO requestDTO
    );

    ProfileUpdateResponseDTO rejectProfileUpdateRequest(
            UUID requestId,
            ProfileUpdateReviewRequestDTO requestDTO
    );
}
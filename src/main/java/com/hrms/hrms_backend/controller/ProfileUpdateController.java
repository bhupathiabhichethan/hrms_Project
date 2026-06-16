package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.ProfileUpdateReviewRequestDTO;
import com.hrms.hrms_backend.dto.response.ProfileUpdateResponseDTO;
import com.hrms.hrms_backend.service.interfaces.ProfileUpdateServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/profile-update-requests")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('HR','ADMIN')")
public class ProfileUpdateController {

    private final ProfileUpdateServiceInterface
            profileUpdateServiceInterface;

    @GetMapping("/pending")
    public List<ProfileUpdateResponseDTO>
    getPendingProfileUpdateRequests() {

        return profileUpdateServiceInterface
                .getPendingProfileUpdateRequests();
    }

    @PutMapping("/{requestId}/approve")
    public ProfileUpdateResponseDTO approveProfileUpdateRequest(
            @PathVariable UUID requestId,
            @RequestBody ProfileUpdateReviewRequestDTO requestDTO
    ) {

        return profileUpdateServiceInterface
                .approveProfileUpdateRequest(
                        requestId,
                        requestDTO
                );
    }

    @PutMapping("/{requestId}/reject")
    public ProfileUpdateResponseDTO rejectProfileUpdateRequest(
            @PathVariable UUID requestId,
            @RequestBody ProfileUpdateReviewRequestDTO requestDTO
    ) {

        return profileUpdateServiceInterface
                .rejectProfileUpdateRequest(
                        requestId,
                        requestDTO
                );
    }
}
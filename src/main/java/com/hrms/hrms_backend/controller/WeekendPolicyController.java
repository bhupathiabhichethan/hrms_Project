package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.WeekendPolicyRequestDTO;
import com.hrms.hrms_backend.dto.response.WeekendPolicyResponseDTO;
import com.hrms.hrms_backend.service.interfaces.WeekendPolicyServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/weekend-policies")
@RequiredArgsConstructor
public class WeekendPolicyController {

    private final WeekendPolicyServiceInterface weekendPolicyServiceInterface;

    @PostMapping
    public ResponseEntity<List<WeekendPolicyResponseDTO>>
    createWeekendPolicies(
            @RequestBody List<WeekendPolicyRequestDTO> requestDTOs
    ) {

        return ResponseEntity.ok(
                weekendPolicyServiceInterface
                        .createWeekendPolicies(requestDTOs)
        );
    }

    @GetMapping
    public ResponseEntity<List<WeekendPolicyResponseDTO>>
    getWeekendPolicies(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {

        return ResponseEntity.ok(
                weekendPolicyServiceInterface
                        .getWeekendPolicies(
                                organizationId,
                                branchId
                        )
        );
    }
}
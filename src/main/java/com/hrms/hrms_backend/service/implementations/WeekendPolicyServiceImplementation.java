package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.WeekendPolicyRequestDTO;
import com.hrms.hrms_backend.dto.response.WeekendPolicyResponseDTO;
import com.hrms.hrms_backend.entity.WeekendPolicy;
import com.hrms.hrms_backend.exception.DuplicateResourceException;
import com.hrms.hrms_backend.mapper.WeekendPolicyMapper;
import com.hrms.hrms_backend.repository.WeekendPolicyRepository;
import com.hrms.hrms_backend.service.interfaces.WeekendPolicyServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WeekendPolicyServiceImplementation
        implements WeekendPolicyServiceInterface {

    private final WeekendPolicyRepository weekendPolicyRepository;

    @Override
    public List<WeekendPolicyResponseDTO> createWeekendPolicies(
            List<WeekendPolicyRequestDTO> requestDTOs
    ) {

        List<WeekendPolicy> policies = requestDTOs.stream()
                .map(requestDTO -> {

                    boolean exists = weekendPolicyRepository
                            .existsByBranchIdAndPolicyNameIgnoreCaseAndDeletedAtIsNull(
                                    requestDTO.getBranchId(),
                                    requestDTO.getPolicyName()
                            );

                    if (exists) {
                        throw new DuplicateResourceException(
                                "Weekend policy already exists: "
                                        + requestDTO.getPolicyName()
                        );
                    }

                    if (Boolean.TRUE.equals(requestDTO.getActive())) {

                        weekendPolicyRepository
                                .findByOrganizationIdAndBranchIdAndActiveTrueAndDeletedAtIsNull(
                                        requestDTO.getOrganizationId(),
                                        requestDTO.getBranchId()
                                )
                                .ifPresent(existingPolicy -> {

                                    existingPolicy.setActive(false);
                                    existingPolicy.setModifiedAt(LocalDateTime.now());
                                    existingPolicy.setModifiedBy(
                                            requestDTO.getCreatedBy()
                                    );

                                    weekendPolicyRepository.save(existingPolicy);
                                });
                    }

                    return WeekendPolicyMapper.toWeekendPolicyEntity(requestDTO);
                })
                .toList();

        return weekendPolicyRepository.saveAll(policies)
                .stream()
                .map(WeekendPolicyMapper::toWeekendPolicyResponse)
                .toList();
    }

    @Override
    public List<WeekendPolicyResponseDTO> getWeekendPolicies(
            UUID organizationId,
            UUID branchId
    ) {

        return weekendPolicyRepository
                .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .map(WeekendPolicyMapper::toWeekendPolicyResponse)
                .toList();
    }
}
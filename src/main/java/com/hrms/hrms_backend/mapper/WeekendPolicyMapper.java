package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.WeekendPolicyRequestDTO;
import com.hrms.hrms_backend.dto.response.WeekendPolicyResponseDTO;
import com.hrms.hrms_backend.entity.WeekendPolicy;

import java.time.LocalDateTime;

public class WeekendPolicyMapper {

    public static WeekendPolicy toWeekendPolicyEntity(
            WeekendPolicyRequestDTO requestDTO
    ) {

        return WeekendPolicy.builder()
                .organizationId(requestDTO.getOrganizationId())
                .branchId(requestDTO.getBranchId())
                .policyName(requestDTO.getPolicyName())
                .mondayOff(requestDTO.getMondayOff())
                .tuesdayOff(requestDTO.getTuesdayOff())
                .wednesdayOff(requestDTO.getWednesdayOff())
                .thursdayOff(requestDTO.getThursdayOff())
                .fridayOff(requestDTO.getFridayOff())
                .saturdayOff(requestDTO.getSaturdayOff())
                .sundayOff(requestDTO.getSundayOff())
                .active(requestDTO.getActive())
                .createdAt(LocalDateTime.now())
                .createdBy(requestDTO.getCreatedBy())
                .build();
    }

    public static WeekendPolicyResponseDTO toWeekendPolicyResponse(
            WeekendPolicy weekendPolicy
    ) {

        return WeekendPolicyResponseDTO.builder()
                .referenceId(weekendPolicy.getReferenceId())
                .organizationId(weekendPolicy.getOrganizationId())
                .branchId(weekendPolicy.getBranchId())
                .policyName(weekendPolicy.getPolicyName())
                .mondayOff(weekendPolicy.getMondayOff())
                .tuesdayOff(weekendPolicy.getTuesdayOff())
                .wednesdayOff(weekendPolicy.getWednesdayOff())
                .thursdayOff(weekendPolicy.getThursdayOff())
                .fridayOff(weekendPolicy.getFridayOff())
                .saturdayOff(weekendPolicy.getSaturdayOff())
                .sundayOff(weekendPolicy.getSundayOff())
                .active(weekendPolicy.getActive())
                .createdAt(weekendPolicy.getCreatedAt())
                .modifiedAt(weekendPolicy.getModifiedAt())
                .build();
    }
}
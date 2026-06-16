package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.response.AppUserResponseDTO;
import com.hrms.hrms_backend.entity.AppUser;

public class AuthMapper {

    public static AppUserResponseDTO toAppUserResponseDTO(AppUser appUser) {
        return AppUserResponseDTO.builder()
                .referenceId(appUser.getReferenceId())
                .organizationId(appUser.getOrganizationId())
                .branchId(appUser.getBranchId())
                .employeeId(appUser.getEmployeeId())
                .username(appUser.getUsername())
                .email(appUser.getEmail())
                .role(appUser.getRole())
                .active(appUser.getActive())
                .lastLogin(appUser.getLastLogin())
                .createdAt(appUser.getCreatedAt())
                .build();
    }
}
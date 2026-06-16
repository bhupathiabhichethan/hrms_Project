package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.DepartmentRequestDTO;
import com.hrms.hrms_backend.dto.response.DepartmentResponseDTO;
import com.hrms.hrms_backend.entity.Department;

import java.time.LocalDateTime;

public class DepartmentMapper {

    private DepartmentMapper() {
    }

    public static Department toEntity(DepartmentRequestDTO requestDTO) {

        if (requestDTO == null) {
            return null;
        }

        return Department.builder()
//                .organizationId(requestDTO.getOrganizationId())
//                .branchId(requestDTO.getBranchId())
                .parentDepartmentId(requestDTO.getParentDepartmentId())
                .departmentName(requestDTO.getDepartmentName())
                .departmentCode(requestDTO.getDepartmentCode())
                .description(requestDTO.getDescription())
                .createdAt(LocalDateTime.now())
//                .createdBy(requestDTO.getCreatedBy())
                .build();
    }

    public static DepartmentResponseDTO toResponseDTO(Department department) {

        if (department == null) {
            return null;
        }

        return DepartmentResponseDTO.builder()
                .referenceId(department.getReferenceId())
                .organizationId(department.getOrganizationId())
                .branchId(department.getBranchId())
                .parentDepartmentId(department.getParentDepartmentId())
                .departmentName(department.getDepartmentName())
                .departmentCode(department.getDepartmentCode())
                .description(department.getDescription())
                .createdAt(department.getCreatedAt())
                .modifiedAt(department.getModifiedAt())
                .createdBy(
                        department.getCreatedBy()
                )
                .modifiedBy(
                        department.getModifiedBy()
                )
                .build();
    }
}
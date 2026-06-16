package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.DepartmentRequestDTO;
import com.hrms.hrms_backend.dto.response.DepartmentResponseDTO;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;

public interface DepartmentServiceInterface {

    List<DepartmentResponseDTO> createDepartments(
            List<DepartmentRequestDTO> requestDTOs
    );

    DepartmentResponseDTO getDepartmentById(
            UUID departmentId,
            UUID organizationId,
            UUID branchId
    );

    Page<DepartmentResponseDTO> getAllDepartments(
            UUID organizationId,
            UUID branchId,
            int page,
            int size,
            String search,
            String sortBy
    );

    DepartmentResponseDTO updateDepartment(
            UUID departmentId,
            DepartmentRequestDTO requestDTO
    );

    void deleteDepartment(
            UUID departmentId,
            UUID organizationId,
            UUID branchId
    );
}
package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.EmployeeRequestDTO;
import com.hrms.hrms_backend.dto.request.GenerateEmployeeCredentialsRequestDTO;
import com.hrms.hrms_backend.dto.response.EmployeeHierarchyResponseDTO;
import com.hrms.hrms_backend.dto.response.EmployeeResponseDTO;
import com.hrms.hrms_backend.dto.response.GenerateEmployeeCredentialsResponseDTO;
import com.hrms.hrms_backend.entity.Employee;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface EmployeeServiceInterface {

    List<EmployeeResponseDTO> createEmployees(List<EmployeeRequestDTO> requestDTOs);

    EmployeeResponseDTO getEmployeeById(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );
//
//    List<EmployeeResponseDTO> getAllEmployees(
//            UUID organizationId,
//            UUID branchId
//    );
//
//    Page<EmployeeResponseDTO> getEmployeesWithPagination(
//            UUID organizationId,
//            UUID branchId,
//            int page,
//            int size,
//            String sortBy,
//            String sortDir
//    );
//
//    List<EmployeeResponseDTO> searchEmployees(
//            UUID organizationId,
//            UUID branchId,
//            String keyword
//    );

    Page<EmployeeResponseDTO> getEmployees(
            UUID organizationId,
            UUID branchId,
            int page,
            int size,
            String search,
            String sortBy,
            String sortDir,
            Employee.EmployeeStatus status,
            UUID departmentId,
            UUID positionId
    );

    EmployeeResponseDTO updateEmployee(
            UUID employeeId,
            EmployeeRequestDTO requestDTO
    );

    void deleteEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    EmployeeResponseDTO assignManager(
            UUID employeeId,
            UUID managerId,
            UUID organizationId,
            UUID branchId
    );

    List<EmployeeResponseDTO> getDirectSubordinates(
            UUID managerId,
            UUID organizationId,
            UUID branchId
    );

    EmployeeHierarchyResponseDTO getEmployeeHierarchy(
            UUID managerId,
            UUID organizationId,
            UUID branchId
    );

    GenerateEmployeeCredentialsResponseDTO
    generateEmployeeCredentials(
            UUID employeeId,
            GenerateEmployeeCredentialsRequestDTO requestDTO
    );
}
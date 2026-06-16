package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.EmployeeRequestDTO;
import com.hrms.hrms_backend.dto.request.GenerateEmployeeCredentialsRequestDTO;
import com.hrms.hrms_backend.dto.response.EmployeeHierarchyResponseDTO;
import com.hrms.hrms_backend.dto.response.EmployeeResponseDTO;
import com.hrms.hrms_backend.dto.response.GenerateEmployeeCredentialsResponseDTO;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.service.interfaces.EmployeeServiceInterface;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('HR','ADMIN')")
public class EmployeeController {

    private final EmployeeServiceInterface employeeServiceInterface;

    @PostMapping
    public List<EmployeeResponseDTO> createEmployees(
            @Valid @RequestBody List<EmployeeRequestDTO> requestDTOs
    ) {
        return employeeServiceInterface.createEmployees(requestDTOs);
    }

    @GetMapping("/{employeeId}")
    public EmployeeResponseDTO getEmployeeById(
            @PathVariable UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return employeeServiceInterface.getEmployeeById(employeeId, organizationId, branchId);
    }

    @GetMapping
    public Page<EmployeeResponseDTO> getEmployees(

            @RequestParam UUID organizationId,

            @RequestParam UUID branchId,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "")
            String search,

            @RequestParam(defaultValue = "firstName")
            String sortBy,

            @RequestParam(defaultValue = "asc")
            String sortDir,

            @RequestParam(required = false)
            Employee.EmployeeStatus status,

            @RequestParam(required = false)
            UUID departmentId,

            @RequestParam(required = false)
            UUID positionId
    ) {

        return employeeServiceInterface.getEmployees(
                organizationId,
                branchId,
                page,
                size,
                search,
                sortBy,
                sortDir,
                status,
                departmentId,
                positionId
        );
    }

//    @GetMapping("/page")
//    public Page<EmployeeResponseDTO> getEmployeesWithPagination(
//            @RequestParam UUID organizationId,
//            @RequestParam UUID branchId,
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "5") int size,
//            @RequestParam(defaultValue = "firstName") String sortBy,
//            @RequestParam(defaultValue = "asc") String sortDir
//    ) {
//        return employeeServiceInterface.getEmployeesWithPagination(
//                organizationId,
//                branchId,
//                page,
//                size,
//                sortBy,
//                sortDir
//        );
//    }
//
//    @GetMapping("/search")
//    public List<EmployeeResponseDTO> searchEmployees(
//            @RequestParam UUID organizationId,
//            @RequestParam UUID branchId,
//            @RequestParam String keyword
//    ) {
//        return employeeServiceInterface.searchEmployees(
//                organizationId,
//                branchId,
//                keyword
//        );
//    }

    @PutMapping("/{employeeId}")
    public EmployeeResponseDTO updateEmployee(
            @PathVariable UUID employeeId,
            @Valid @RequestBody EmployeeRequestDTO requestDTO
    ) {
        return employeeServiceInterface.updateEmployee(employeeId, requestDTO);
    }

    @DeleteMapping("/{employeeId}")
    public String deleteEmployee(
            @PathVariable UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        employeeServiceInterface.deleteEmployee(employeeId, organizationId, branchId);
        return "Employee deleted successfully";
    }

    @PutMapping("/{employeeId}/manager/{managerId}")
    public EmployeeResponseDTO assignManager(
            @PathVariable UUID employeeId,
            @PathVariable UUID managerId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return employeeServiceInterface.assignManager(
                employeeId,
                managerId,
                organizationId,
                branchId
        );
    }

    @GetMapping("/{managerId}/subordinates")
    public List<EmployeeResponseDTO> getDirectSubordinates(
            @PathVariable UUID managerId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return employeeServiceInterface.getDirectSubordinates(
                managerId,
                organizationId,
                branchId
        );
    }

    @GetMapping("/{managerId}/hierarchy")
    public EmployeeHierarchyResponseDTO getEmployeeHierarchy(
            @PathVariable UUID managerId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return employeeServiceInterface.getEmployeeHierarchy(
                managerId,
                organizationId,
                branchId
        );
    }

    @PostMapping("/{employeeId}/generate-credentials")
    public GenerateEmployeeCredentialsResponseDTO
    generateEmployeeCredentials(
            @PathVariable UUID employeeId,
            @RequestBody GenerateEmployeeCredentialsRequestDTO requestDTO
    ) {

        return employeeServiceInterface
                .generateEmployeeCredentials(
                        employeeId,
                        requestDTO
                );
    }
}
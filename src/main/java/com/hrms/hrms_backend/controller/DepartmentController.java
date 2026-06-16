package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.DepartmentRequestDTO;
import com.hrms.hrms_backend.dto.response.DepartmentResponseDTO;
import com.hrms.hrms_backend.service.interfaces.DepartmentServiceInterface;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('HR','ADMIN')")
public class DepartmentController {

    private final DepartmentServiceInterface departmentServiceInterface;

    @PostMapping("/create-departments")
    public List<DepartmentResponseDTO> createDepartments(
            @Valid @RequestBody
            List<DepartmentRequestDTO> requestDTOs
    ) {

        return departmentServiceInterface
                .createDepartments(requestDTOs);
    }

    @GetMapping("/{departmentId}")
    public DepartmentResponseDTO getDepartmentById(
            @PathVariable UUID departmentId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {

        return departmentServiceInterface
                .getDepartmentById(
                        departmentId,
                        organizationId,
                        branchId
                );
    }

    @GetMapping
    public Page<DepartmentResponseDTO> getAllDepartments(

            @RequestParam UUID organizationId,

            @RequestParam UUID branchId,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "")
            String search,

            @RequestParam(defaultValue = "departmentName")
            String sortBy
    ) {

        return departmentServiceInterface
                .getAllDepartments(
                        organizationId,
                        branchId,
                        page,
                        size,
                        search,
                        sortBy
                );
    }

    @PutMapping("/{departmentId}")
    public DepartmentResponseDTO updateDepartment(
            @PathVariable UUID departmentId,
            @Valid @RequestBody
            DepartmentRequestDTO requestDTO
    ) {

        return departmentServiceInterface
                .updateDepartment(
                        departmentId,
                        requestDTO
                );
    }

    @DeleteMapping("/{departmentId}")
    public String deleteDepartment(
            @PathVariable UUID departmentId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {

        departmentServiceInterface.deleteDepartment(
                departmentId,
                organizationId,
                branchId
        );

        return "Department deleted successfully";
    }
}
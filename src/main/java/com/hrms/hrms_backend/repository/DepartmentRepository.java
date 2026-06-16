package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Department;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DepartmentRepository
        extends JpaRepository<Department, UUID> {

    boolean existsByDepartmentCodeAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            String departmentCode,
            UUID organizationId,
            UUID branchId
    );

    Optional<Department>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    Page<Department>
    findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            Pageable pageable
    );

    Page<Department>
    findByOrganizationIdAndBranchIdAndDeletedAtIsNullAndDepartmentNameContainingIgnoreCaseOrDepartmentCodeContainingIgnoreCase(
            UUID organizationId,
            UUID branchId,
            String departmentName,
            String departmentCode,
            Pageable pageable
    );
}
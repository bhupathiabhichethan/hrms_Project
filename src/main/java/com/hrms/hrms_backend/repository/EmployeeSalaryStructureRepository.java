package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.EmployeeSalaryStructure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeSalaryStructureRepository
        extends JpaRepository<EmployeeSalaryStructure, UUID> {

    Optional<EmployeeSalaryStructure>
    findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<EmployeeSalaryStructure>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<EmployeeSalaryStructure>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    boolean existsByEmployeeIdAndComponentIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID componentId
    );

    boolean existsByEmployeeIdAndComponentIdAndEffectiveFromAndDeletedAtIsNull(
            UUID employeeId,
            UUID componentId,
            LocalDate effectiveFrom
    );

    List<EmployeeSalaryStructure>
    findByEmployeeIdAndComponentIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID componentId
    );

    Optional<EmployeeSalaryStructure>
    findFirstByEmployeeIdAndComponentIdAndEffectiveToIsNullAndDeletedAtIsNullOrderByEffectiveFromDesc(
            UUID employeeId,
            UUID componentId
    );

    List<EmployeeSalaryStructure>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndEffectiveFromLessThanEqualAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId,
            LocalDate effectiveFrom
    );

    List<Employee> findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );
}
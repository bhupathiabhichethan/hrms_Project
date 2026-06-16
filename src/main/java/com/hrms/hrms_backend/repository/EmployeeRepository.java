package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    Optional<Employee> findByEmployeeCode(String employeeCode);

    Optional<Employee> findByEmail(String email);

    Optional<Employee> findByWorkEmail(String workEmail);


    List<Employee>
    findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );

    boolean existsByEmployeeCode(String employeeCode);

    boolean existsByEmail(String email);

    boolean existsByWorkEmail(String workEmail);

    boolean existsByPanHash(String panHash);

    boolean existsByAadharHash(String aadharHash);

    boolean existsByBankAccountHash(String bankAccountHash);

    boolean existsByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<Employee> findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<Employee> findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<Employee> findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );

    Page<Employee> findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            Pageable pageable
    );

    List<Employee>
    findByOrganizationIdAndBranchIdAndDeletedAtIsNullAndFirstNameContainingIgnoreCaseOrOrganizationIdAndBranchIdAndDeletedAtIsNullAndEmailContainingIgnoreCaseOrOrganizationIdAndBranchIdAndDeletedAtIsNullAndEmployeeCodeContainingIgnoreCase(
            UUID organizationId1,
            UUID branchId1,
            String firstName,
            UUID organizationId2,
            UUID branchId2,
            String email,
            UUID organizationId3,
            UUID branchId3,
            String employeeCode
    );

    List<Employee> findByManagerIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID managerId,
            UUID organizationId,
            UUID branchId
    );

    long countByPositionId(UUID positionId);

    long countByPositionIdAndDeletedAtIsNull(UUID positionId);

    List<Employee> findByManagerIdAndDeletedAtIsNull(UUID managerId);


    Page<Employee> findAll(
            Specification<Employee> specification,
            Pageable pageable
    );

    List<Employee>
    findByProbationEndDateAndDeletedAtIsNull(
            LocalDate probationEndDate
    );
}
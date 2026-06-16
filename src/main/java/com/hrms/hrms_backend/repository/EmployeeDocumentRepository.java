package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.EmployeeDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeDocumentRepository
        extends JpaRepository<EmployeeDocument, UUID> {

    List<EmployeeDocument>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<EmployeeDocument>
    findByOrganizationIdAndBranchIdAndVerifiedFalseAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );

    List<EmployeeDocument>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndIsCurrentTrueAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    Optional<EmployeeDocument>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    Optional<EmployeeDocument>
    findTopByEmployeeIdAndDocumentTypeAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByVersionNoDesc(
            UUID employeeId,
            EmployeeDocument.DocumentType documentType,
            UUID organizationId,
            UUID branchId
    );

    List<EmployeeDocument>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndIsCurrentTrueAndVerifiedTrueAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<EmployeeDocument>
    findByExpiryDateBetweenAndIsCurrentTrueAndVerifiedTrueAndDeletedAtIsNull(
            LocalDate startDate,
            LocalDate endDate
    );
}
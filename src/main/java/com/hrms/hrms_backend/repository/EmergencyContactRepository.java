package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.EmergencyContact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmergencyContactRepository extends JpaRepository<EmergencyContact, UUID> {

    List<EmergencyContact> findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    Optional<EmergencyContact> findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<EmergencyContact> findByEmployeeIdAndOrganizationIdAndBranchIdAndIsPrimaryTrueAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );
    List<EmergencyContact>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );


}
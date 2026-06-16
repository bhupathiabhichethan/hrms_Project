package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.SalaryComponent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SalaryComponentRepository extends JpaRepository<SalaryComponent, UUID> {

    boolean existsByBranchIdAndComponentNameIgnoreCaseAndDeletedAtIsNull(
            UUID branchId,
            String componentName
    );

    Optional<SalaryComponent> findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<SalaryComponent>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<SalaryComponent>
    findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );
}
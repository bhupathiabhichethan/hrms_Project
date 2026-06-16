package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.DevelopmentPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DevelopmentPlanRepository extends JpaRepository<DevelopmentPlan, UUID> {

    Optional<DevelopmentPlan> findByReferenceIdAndDeletedAtIsNull(
            UUID referenceId
    );

    Optional<DevelopmentPlan>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );


    List<DevelopmentPlan>
    findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );

    List<DevelopmentPlan>
    findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    Optional<DevelopmentPlan>
    findByEmployeeIdAndPlanTitleAndDeletedAtIsNull(
            UUID employeeId,
            String planTitle
    );
}
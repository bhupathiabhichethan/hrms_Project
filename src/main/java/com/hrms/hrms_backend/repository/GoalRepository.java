package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Goal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GoalRepository extends JpaRepository<Goal, UUID> {

    Optional<Goal> findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<Goal> findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<Goal> findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );


    List<Goal> findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<Goal> findAllByReviewCycleIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID reviewCycleId,
            UUID organizationId,
            UUID branchId
    );

    Optional<Goal>
    findByEmployeeIdAndReviewCycleIdAndTitleAndDeletedAtIsNull(
            UUID employeeId,
            UUID reviewCycleId,
            String title
    );
}
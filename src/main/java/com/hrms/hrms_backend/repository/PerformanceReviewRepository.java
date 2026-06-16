package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.PerformanceReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PerformanceReviewRepository extends JpaRepository<PerformanceReview, UUID> {

    Optional<PerformanceReview> findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<PerformanceReview> findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<PerformanceReview> findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );

    List<PerformanceReview> findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<PerformanceReview> findAllByReviewerEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID reviewerEmployeeId,
            UUID organizationId,
            UUID branchId
    );

    List<PerformanceReview> findAllByReviewCycleIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID reviewCycleId,
            UUID organizationId,
            UUID branchId
    );
    Optional<PerformanceReview>
    findByEmployeeIdAndReviewCycleIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID reviewCycleId
    );


}
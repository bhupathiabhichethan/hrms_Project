package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FeedbackRepository extends JpaRepository<Feedback, UUID> {

    Optional<Feedback> findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<Feedback> findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<Feedback> findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );

    List<Feedback> findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<Feedback> findAllByGivenByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID givenByEmployeeId,
            UUID organizationId,
            UUID branchId
    );
}
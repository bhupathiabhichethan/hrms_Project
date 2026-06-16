package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InterviewRepository extends JpaRepository<Interview, UUID> {

    Optional<Interview> findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<Interview>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<Interview>
    findByApplicationIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID applicationId,
            UUID organizationId,
            UUID branchId
    );

    List<Interview>
    findByInterviewerEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID interviewerEmployeeId,
            UUID organizationId,
            UUID branchId
    );

    long countByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );
}
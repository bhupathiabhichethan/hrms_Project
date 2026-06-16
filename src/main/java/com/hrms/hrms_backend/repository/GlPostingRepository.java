package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.GlPosting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface GlPostingRepository extends JpaRepository<GlPosting, UUID> {

    List<GlPosting>
    findByPayrollIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID payrollId,
            UUID organizationId,
            UUID branchId
    );
}
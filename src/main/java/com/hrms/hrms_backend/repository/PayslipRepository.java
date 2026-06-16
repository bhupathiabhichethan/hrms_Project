package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Payslip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PayslipRepository extends JpaRepository<Payslip, UUID> {

    Optional<Payslip> findByPayrollIdAndDeletedAtIsNull(UUID payrollId);

    Optional<Payslip>
    findByPayrollIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID payrollId,
            UUID organizationId,
            UUID branchId
    );

    List<Payslip> findByPayrollIdInAndDeletedAtIsNullOrderByGeneratedAtDesc(List<UUID> payrollIds);

}
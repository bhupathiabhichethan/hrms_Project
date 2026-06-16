package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Payroll;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PayrollRepository extends JpaRepository<Payroll, UUID> {

    Optional<Payroll> findByReferenceIdAndDeletedAtIsNull(UUID referenceId);

    Optional<Payroll>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );


    List<Payroll>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    boolean existsByEmployeeIdAndPayCycleIdAndPayPeriodStartAndPayPeriodEndAndDeletedAtIsNull(
            UUID employeeId,
            UUID payCycleId,
            LocalDate payPeriodStart,
            LocalDate payPeriodEnd
    );

    List<Payroll> findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByPayPeriodStartDesc(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<Payroll> findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            Payroll.PayrollStatus status
    );
    List<Payroll> findByOrganizationIdAndBranchIdAndPayPeriodStartAndPayPeriodEndAndStatusAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            LocalDate payPeriodStart,
            LocalDate payPeriodEnd,
            Payroll.PayrollStatus status
    );
}
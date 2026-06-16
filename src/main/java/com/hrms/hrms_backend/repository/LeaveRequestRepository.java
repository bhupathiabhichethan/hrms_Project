package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, UUID> {

    Optional<LeaveRequest> findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    List<LeaveRequest> findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<LeaveRequest> findByReviewedByAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID reviewedBy,
            UUID organizationId,
            UUID branchId
    );

    List<LeaveRequest> findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            LeaveRequest.LeaveStatus status
    );

    List<LeaveRequest> findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );

    // ================= PAYROLL INTEGRATION =================
    // Used by payroll engine to fetch approved leaves that overlap
    // with the payroll period.
    //
    // Logic:
    // leave.startDate <= payPeriodEnd
    // AND leave.endDate >= payPeriodStart
    List<LeaveRequest>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId,
            LeaveRequest.LeaveStatus status,
            LocalDate payPeriodEnd,
            LocalDate payPeriodStart
    );


    List<LeaveRequest>
    findByEmployeeIdAndStatusAndDeletedAtIsNull(
            UUID employeeId,
            LeaveRequest.LeaveStatus status
    );

    Page<LeaveRequest>
    findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            Pageable pageable
    );


    long countByOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId
    );

    long countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
            UUID organizationId,
            UUID branchId,
            LeaveRequest.LeaveStatus status
    );
}
package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LeaveBalanceRepository
        extends JpaRepository<LeaveBalance, UUID> {

    Optional<LeaveBalance>
    findByEmployeeIdAndLeaveTypeIdAndLeaveYearAndDeletedAtIsNull(
            UUID employeeId,
            UUID leaveTypeId,
            Integer leaveYear
    );

    List<LeaveBalance>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    Optional<LeaveBalance>
    findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID organizationId,
            UUID branchId
    );

    //ESS purpose
    List<LeaveBalance> findByEmployeeIdAndDeletedAtIsNull(UUID employeeId);
}
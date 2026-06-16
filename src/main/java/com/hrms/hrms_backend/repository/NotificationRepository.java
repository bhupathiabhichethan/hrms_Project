package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    List<Notification> findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<Notification> findByEmployeeIdAndOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID employeeId,
            UUID organizationId,
            UUID branchId,
            Notification.NotificationStatus status
    );
    Optional<Notification> findByReferenceIdAndEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID referenceId,
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    long countByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    long countByEmployeeIdAndOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId,
            Notification.NotificationStatus status
    );

    List<Notification>
    findByEmployeeIdAndOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
            UUID employeeId,
            UUID organizationId,
            UUID branchId,
            Notification.NotificationStatus status
    );
}
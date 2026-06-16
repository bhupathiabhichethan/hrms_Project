package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;
public interface AuditLogRepository
        extends JpaRepository<AuditLog, UUID> {

    List<AuditLog>
    findByOrganizationIdAndBranchIdOrderByCreatedAtDesc(
            UUID organizationId,
            UUID branchId
    );

    List<AuditLog>
    findByOrganizationIdAndBranchIdAndTableNameOrderByCreatedAtDesc(
            UUID organizationId,
            UUID branchId,
            String tableName
    );

    List<AuditLog>
    findByOrganizationIdAndBranchIdAndRecordIdOrderByCreatedAtDesc(
            UUID organizationId,
            UUID branchId,
            UUID recordId
    );

    List<AuditLog>
    findByOrganizationIdAndBranchIdAndPerformerIdOrderByCreatedAtDesc(
            UUID organizationId,
            UUID branchId,
            UUID performerId
    );
}
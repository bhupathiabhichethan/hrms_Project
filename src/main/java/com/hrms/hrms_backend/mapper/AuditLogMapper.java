package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.AuditLogRequestDTO;
import com.hrms.hrms_backend.dto.response.AuditLogResponseDTO;
import com.hrms.hrms_backend.entity.AuditLog;

public class AuditLogMapper {

    private AuditLogMapper() {
    }

    public static AuditLog toEntity(
            AuditLogRequestDTO dto
    ) {

        if (dto == null) {
            return null;
        }

        return AuditLog.builder()
                .organizationId(
                        dto.getOrganizationId()
                )
                .branchId(
                        dto.getBranchId()
                )
                .performerId(
                        dto.getPerformerId()
                )
                .actionType(
                        dto.getActionType()
                )
                .tableName(
                        dto.getTableName()
                )
                .recordId(
                        dto.getRecordId()
                )
                .oldValues(
                        dto.getOldValues()
                )
                .newValues(
                        dto.getNewValues()
                )
                .build();
    }

    public static AuditLogResponseDTO toResponse(
            AuditLog auditLog
    ) {

        if (auditLog == null) {
            return null;
        }

        return AuditLogResponseDTO.builder()
                .referenceId(
                        auditLog.getReferenceId()
                )
                .organizationId(
                        auditLog.getOrganizationId()
                )
                .branchId(
                        auditLog.getBranchId()
                )
                .performerId(
                        auditLog.getPerformerId()
                )
                .actionType(
                        auditLog.getActionType()
                )
                .tableName(
                        auditLog.getTableName()
                )
                .recordId(
                        auditLog.getRecordId()
                )
                .oldValues(
                        auditLog.getOldValues()
                )
                .newValues(
                        auditLog.getNewValues()
                )
                .createdAt(
                        auditLog.getCreatedAt()
                )
                .build();
    }
}
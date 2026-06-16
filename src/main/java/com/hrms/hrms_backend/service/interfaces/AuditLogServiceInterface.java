package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.AuditLogRequestDTO;
import com.hrms.hrms_backend.dto.response.AuditLogResponseDTO;

import java.util.List;
import java.util.UUID;

public interface AuditLogServiceInterface {

    AuditLogResponseDTO createAuditLog(
            AuditLogRequestDTO requestDTO
    );

    List<AuditLogResponseDTO> getAuditLogsByOrganization(
            UUID organizationId,
            UUID branchId
    );

    List<AuditLogResponseDTO> getAuditLogsByTable(
            UUID organizationId,
            UUID branchId,
            String tableName
    );

    List<AuditLogResponseDTO> getAuditLogsByRecord(
            UUID organizationId,
            UUID branchId,
            UUID recordId
    );

    List<AuditLogResponseDTO> getAuditLogsByPerformer(
            UUID organizationId,
            UUID branchId,
            UUID performerId
    );
}
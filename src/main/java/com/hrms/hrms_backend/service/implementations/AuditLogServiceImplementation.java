package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.AuditLogRequestDTO;
import com.hrms.hrms_backend.dto.response.AuditLogResponseDTO;
import com.hrms.hrms_backend.entity.AuditLog;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.mapper.AuditLogMapper;
import com.hrms.hrms_backend.repository.AuditLogRepository;
import com.hrms.hrms_backend.service.interfaces.AuditLogServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImplementation
        implements AuditLogServiceInterface {

    private final AuditLogRepository auditLogRepository;

    @Override
    public AuditLogResponseDTO createAuditLog(
            AuditLogRequestDTO requestDTO
    ) {

        if (requestDTO.getOrganizationId() == null) {

            throw new InvalidRequestException(
                    "Organization id is required"
            );
        }

        if (requestDTO.getBranchId() == null) {

            throw new InvalidRequestException(
                    "Branch id is required"
            );
        }

        if (requestDTO.getActionType() == null
                || requestDTO.getActionType().isBlank()) {

            throw new InvalidRequestException(
                    "Action type is required"
            );
        }

        if (requestDTO.getTableName() == null
                || requestDTO.getTableName().isBlank()) {

            throw new InvalidRequestException(
                    "Table name is required"
            );
        }

        AuditLog auditLog =
                AuditLogMapper.toEntity(requestDTO);

        AuditLog savedAuditLog =
                auditLogRepository.save(auditLog);

        return AuditLogMapper.toResponse(
                savedAuditLog
        );
    }

    @Override
    public List<AuditLogResponseDTO> getAuditLogsByOrganization(
            UUID organizationId,
            UUID branchId
    ) {

        return auditLogRepository
                .findByOrganizationIdAndBranchIdOrderByCreatedAtDesc(
                        organizationId,
                        branchId
                )
                .stream()
                .map(AuditLogMapper::toResponse)
                .toList();
    }

    @Override
    public List<AuditLogResponseDTO> getAuditLogsByTable(
            UUID organizationId,
            UUID branchId,
            String tableName
    ) {

        return auditLogRepository
                .findByOrganizationIdAndBranchIdAndTableNameOrderByCreatedAtDesc(
                        organizationId,
                        branchId,
                        tableName
                )
                .stream()
                .map(AuditLogMapper::toResponse)
                .toList();
    }

    @Override
    public List<AuditLogResponseDTO> getAuditLogsByRecord(
            UUID organizationId,
            UUID branchId,
            UUID recordId
    ) {

        return auditLogRepository
                .findByOrganizationIdAndBranchIdAndRecordIdOrderByCreatedAtDesc(
                        organizationId,
                        branchId,
                        recordId
                )
                .stream()
                .map(AuditLogMapper::toResponse)
                .toList();
    }

    @Override
    public List<AuditLogResponseDTO> getAuditLogsByPerformer(
            UUID organizationId,
            UUID branchId,
            UUID performerId
    ) {

        return auditLogRepository
                .findByOrganizationIdAndBranchIdAndPerformerIdOrderByCreatedAtDesc(
                        organizationId,
                        branchId,
                        performerId
                )
                .stream()
                .map(AuditLogMapper::toResponse)
                .toList();
    }
}
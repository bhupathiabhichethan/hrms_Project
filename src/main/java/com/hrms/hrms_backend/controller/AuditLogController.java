package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.response.AuditLogResponseDTO;
import com.hrms.hrms_backend.service.interfaces.AuditLogServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('HR','ADMIN','MANAGER')")
public class AuditLogController {

    private final AuditLogServiceInterface auditLogServiceInterface;

    @GetMapping
    public List<AuditLogResponseDTO> getAuditLogsByOrganization(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return auditLogServiceInterface.getAuditLogsByOrganization(
                organizationId,
                branchId
        );
    }

    @GetMapping("/table/{tableName}")
    public List<AuditLogResponseDTO> getAuditLogsByTable(
            @PathVariable String tableName,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return auditLogServiceInterface.getAuditLogsByTable(
                organizationId,
                branchId,
                tableName
        );
    }

    @GetMapping("/record/{recordId}")
    public List<AuditLogResponseDTO> getAuditLogsByRecord(
            @PathVariable UUID recordId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ){
        return auditLogServiceInterface.getAuditLogsByRecord(
                organizationId,
                branchId,
                recordId
        );
    }

    @GetMapping("/performer/{performerId}")
    public List<AuditLogResponseDTO> getAuditLogsByPerformer(
            @PathVariable UUID performerId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ){
        return auditLogServiceInterface.getAuditLogsByPerformer(
                organizationId,
                branchId,
                performerId
        );
    }
}
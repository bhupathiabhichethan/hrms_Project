package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.EmployeeDocument;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDocumentBulkStatusUpdateRequestDTO {

    private List<UUID> documentIds;

    private EmployeeDocument.DocumentStatus status;

    private String remarks;
}
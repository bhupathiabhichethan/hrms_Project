package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.EmployeeDocument;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDocumentResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private UUID employeeId;

    private String employeeName;

    private String employeeCode;

    private EmployeeDocument.DocumentType documentType;

    private String documentName;

    private String filePath;

    private String originalFileName;

    private String storedFileName;

    private String contentType;

    private Long fileSize;

    private LocalDate issueDate;

    private LocalDate expiryDate;

    private Integer versionNo;

    private Boolean isCurrent;

    private Boolean verified;

    private EmployeeDocument.DocumentStatus status;

    private String remarks;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private UUID createdBy;

    private UUID modifiedBy;
}
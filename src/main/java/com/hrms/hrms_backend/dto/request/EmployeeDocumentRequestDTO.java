package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.EmployeeDocument;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDocumentRequestDTO {

    private UUID employeeId;

    private EmployeeDocument.DocumentType documentType;

    private String documentName;

    private String filePath;

    private LocalDate issueDate;

    private LocalDate expiryDate;

    private String remarks;
}
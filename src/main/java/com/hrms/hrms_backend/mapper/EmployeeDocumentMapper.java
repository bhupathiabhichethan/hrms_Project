package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.EmployeeDocumentRequestDTO;
import com.hrms.hrms_backend.dto.response.EmployeeDocumentResponseDTO;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.EmployeeDocument;

public class EmployeeDocumentMapper {

    private EmployeeDocumentMapper() {
    }

    public static EmployeeDocument toEntity(
            EmployeeDocumentRequestDTO dto
    ) {

        return EmployeeDocument.builder()
                .employeeId(dto.getEmployeeId())
                .documentType(dto.getDocumentType())
                .documentName(dto.getDocumentName())
                .filePath(dto.getFilePath())
                .issueDate(dto.getIssueDate())
                .expiryDate(dto.getExpiryDate())
                .versionNo(1)

                // document uploaded but not yet active
                .isCurrent(false)

                // waiting for HR verification
                .verified(false)

                .remarks(dto.getRemarks())
                .build();
    }

    public static EmployeeDocumentResponseDTO toResponse(
            EmployeeDocument document,
            Employee employee
    ) {

        return EmployeeDocumentResponseDTO.builder()
                .referenceId(document.getReferenceId())
                .organizationId(document.getOrganizationId())
                .branchId(document.getBranchId())
                .employeeId(document.getEmployeeId())

                .employeeName(
                        employee != null
                                ? getFullName(employee)
                                : null
                )

                .employeeCode(
                        employee != null
                                ? employee.getEmployeeCode()
                                : null
                )

                .documentType(document.getDocumentType())

                .documentName(document.getDocumentName())

                .filePath(document.getFilePath())

                .originalFileName(document.getOriginalFileName())

                .storedFileName(document.getStoredFileName())

                .contentType(document.getContentType())

                .fileSize(document.getFileSize())

                .issueDate(document.getIssueDate())

                .expiryDate(document.getExpiryDate())

                .versionNo(document.getVersionNo())

                .isCurrent(document.getIsCurrent())

                .verified(document.getVerified())

                .status(document.getStatus())

                .remarks(document.getRemarks())

                .createdAt(document.getCreatedAt())

                .modifiedAt(document.getModifiedAt())

                .createdBy(document.getCreatedBy())

                .modifiedBy(document.getModifiedBy())

                .build();
    }

    private static String getFullName(
            Employee employee
    ) {

        return employee.getLastName() == null
                ? employee.getFirstName()
                : employee.getFirstName()
                + " "
                + employee.getLastName();
    }
}
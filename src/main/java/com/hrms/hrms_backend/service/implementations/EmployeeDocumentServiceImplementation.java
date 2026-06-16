package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.AuditLogRequestDTO;
import com.hrms.hrms_backend.dto.request.EmployeeDocumentBulkStatusUpdateRequestDTO;
import com.hrms.hrms_backend.dto.request.EmployeeDocumentRequestDTO;
import com.hrms.hrms_backend.dto.request.NotificationRequestDTO;
import com.hrms.hrms_backend.dto.response.EmployeeDocumentResponseDTO;
import com.hrms.hrms_backend.dto.response.FileUploadResponseDTO;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.EmployeeDocument;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.EmployeeDocumentMapper;
import com.hrms.hrms_backend.repository.EmployeeDocumentRepository;
import com.hrms.hrms_backend.repository.EmployeeRepository;
import com.hrms.hrms_backend.service.interfaces.*;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployeeDocumentServiceImplementation
        implements EmployeeDocumentServiceInterface {

    private final EmployeeDocumentRepository employeeDocumentRepository;

    private final EmployeeRepository employeeRepository;

    private final AuditLogServiceInterface auditLogServiceInterface;

    private final NotificationServiceInterface notificationServiceInterface;

    private final FileStorageServiceInterface fileStorageServiceInterface;

    private final CurrentUserServiceInterface currentUserServiceInterface;

    private final EmailServiceInterface emailServiceInterface;

    @Override
    public EmployeeDocumentResponseDTO createDocument(
            EmployeeDocumentRequestDTO requestDTO,
            MultipartFile file
    ) {

        validateRequest(requestDTO);

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        UUID createdBy =
                currentUserServiceInterface.getCurrentUserId();

        Employee employee = getEmployee(
                requestDTO.getEmployeeId(),
                organizationId,
                branchId
        );

        EmployeeDocument latestDocument =
                employeeDocumentRepository
                        .findTopByEmployeeIdAndDocumentTypeAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByVersionNoDesc(
                                requestDTO.getEmployeeId(),
                                requestDTO.getDocumentType(),
                                organizationId,
                                branchId
                        )
                        .orElse(null);

        if (latestDocument != null) {

            latestDocument.setIsCurrent(false);

            latestDocument.setModifiedAt(LocalDateTime.now());

            latestDocument.setModifiedBy(createdBy);

            employeeDocumentRepository.save(latestDocument);
        }

        FileUploadResponseDTO uploadResponse =
                fileStorageServiceInterface.uploadFile(
                        file,
                        "documents"
                );

        EmployeeDocument document =
                EmployeeDocumentMapper.toEntity(requestDTO);

        document.setOrganizationId(organizationId);

        document.setBranchId(branchId);

        document.setCreatedBy(createdBy);

        document.setStatus(
                EmployeeDocument.DocumentStatus.PENDING
        );

        document.setFilePath(
                uploadResponse.getFilePath()
        );

        document.setOriginalFileName(
                uploadResponse.getOriginalFileName()
        );

        document.setStoredFileName(
                uploadResponse.getStoredFileName()
        );

        document.setContentType(
                uploadResponse.getContentType()
        );

        document.setFileSize(
                uploadResponse.getFileSize()
        );

        if (latestDocument != null) {

            document.setVersionNo(
                    latestDocument.getVersionNo() + 1
            );
        }

        EmployeeDocument savedDocument =
                employeeDocumentRepository.save(document);

        emailServiceInterface.sendDocumentUploadedEmail(
                employee.getEmail(),
                employee.getFirstName() + " " + employee.getLastName(),
                savedDocument.getDocumentType().name(),
                savedDocument.getDocumentName()
        );

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(savedDocument.getOrganizationId())
                        .branchId(savedDocument.getBranchId())
                        .performerId(createdBy)
                        .actionType("UPLOAD")
                        .tableName("employee_document")
                        .recordId(savedDocument.getReferenceId())
                        .oldValues(Map.of())
                        .newValues(Map.of(
                                "employeeId",
                                savedDocument.getEmployeeId().toString(),

                                "documentType",
                                savedDocument.getDocumentType().name(),

                                "documentName",
                                savedDocument.getDocumentName(),

                                "versionNo",
                                savedDocument.getVersionNo()
                        ))
                        .build()
        );

        notificationServiceInterface.createNotification(
                NotificationRequestDTO.builder()
                        .organizationId(savedDocument.getOrganizationId())
                        .branchId(savedDocument.getBranchId())
                        .employeeId(savedDocument.getEmployeeId())
                        .title("Document Uploaded")
                        .message(
                                savedDocument.getDocumentType().name()
                                        + " document uploaded successfully."
                        )
                        .createdBy(createdBy)
                        .build()
        );

        return EmployeeDocumentMapper.toResponse(
                savedDocument,
                employee
        );
    }

    @Override
    public List<EmployeeDocumentResponseDTO> getEmployeeDocuments(

            UUID employeeId,

            UUID organizationId,

            UUID branchId,

            EmployeeDocument.DocumentType documentType,

            String status
    ) {

        Employee employee =
                getEmployee(
                        employeeId,
                        organizationId,
                        branchId
                );

        List<EmployeeDocument> documents =
                employeeDocumentRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                                employeeId,
                                organizationId,
                                branchId
                        );

        if (documentType != null) {

            documents = documents.stream()
                    .filter(document ->
                            document.getDocumentType() == documentType
                    )
                    .toList();
        }
        if (status != null && !status.isBlank()) {

            EmployeeDocument.DocumentStatus documentStatus =
                    EmployeeDocument.DocumentStatus.valueOf(
                            status.trim().toUpperCase()
                    );

            documents = documents.stream()
                    .filter(document ->
                            document.getStatus() == documentStatus
                    )
                    .toList();
        }

        return documents.stream()
                .map(document ->
                        EmployeeDocumentMapper.toResponse(
                                document,
                                employee
                        )
                )
                .toList();
    }

    @Override
    public List<EmployeeDocumentResponseDTO>
    getCurrentEmployeeDocuments(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        Employee employee =
                getEmployee(
                        employeeId,
                        organizationId,
                        branchId
                );

        return employeeDocumentRepository
                .findByEmployeeIdAndOrganizationIdAndBranchIdAndIsCurrentTrueAndVerifiedTrueAndDeletedAtIsNullOrderByCreatedAtDesc(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(document ->
                        EmployeeDocumentMapper.toResponse(
                                document,
                                employee
                        )
                )
                .toList();
    }
    @Override
    public List<EmployeeDocumentResponseDTO>
    getPendingDocumentVerifications() {

        UUID organizationId =
                currentUserServiceInterface
                        .getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface
                        .getCurrentBranchId();

        List<EmployeeDocument> documents =
                employeeDocumentRepository
                        .findByOrganizationIdAndBranchIdAndVerifiedFalseAndDeletedAtIsNull(
                                organizationId,
                                branchId
                        )
                        .stream()
                        .filter(document ->
                                document.getStatus()
                                        == EmployeeDocument.DocumentStatus.PENDING
                        )
                        .toList();

        return documents.stream()
                .map(document -> {

                    Employee employee = getEmployee(
                            document.getEmployeeId(),
                            document.getOrganizationId(),
                            document.getBranchId()
                    );

                    return EmployeeDocumentMapper.toResponse(
                            document,
                            employee
                    );
                })
                .toList();
    }
    @Override
    public Resource downloadDocument(
            UUID documentId
    ) {

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        EmployeeDocument document =
                employeeDocumentRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                documentId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee document not found"
                                )
                        );

        try {

            Path filePath = Paths
                    .get(document.getFilePath())
                    .normalize();

            Resource resource =
                    new UrlResource(filePath.toUri());

            if (!resource.exists()
                    || !resource.isReadable()) {

                throw new ResourceNotFoundException(
                        "Document file not found"
                );
            }

            return resource;

        } catch (MalformedURLException exception) {

            throw new InvalidRequestException(
                    "Invalid document file path"
            );
        }
    }



    @Override
    public EmployeeDocumentResponseDTO verifyDocument(
            UUID documentId,
            String remarks
    ) {

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        UUID verifiedBy =
                currentUserServiceInterface.getCurrentUserId();

        EmployeeDocument document =
                employeeDocumentRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                documentId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee document not found"
                                )
                        );

        Boolean oldVerified = document.getVerified();

        if (Boolean.TRUE.equals(document.getVerified())) {

            throw new InvalidRequestException(
                    "Document already verified"
            );
        }

        EmployeeDocument currentVerifiedDocument =
                employeeDocumentRepository
                        .findTopByEmployeeIdAndDocumentTypeAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByVersionNoDesc(
                                document.getEmployeeId(),
                                document.getDocumentType(),
                                document.getOrganizationId(),
                                document.getBranchId()
                        )
                        .orElse(null);

        if (currentVerifiedDocument != null
                && Boolean.TRUE.equals(currentVerifiedDocument.getIsCurrent())
                && Boolean.TRUE.equals(currentVerifiedDocument.getVerified())
                && !currentVerifiedDocument.getReferenceId()
                .equals(document.getReferenceId())) {

            currentVerifiedDocument.setIsCurrent(false);

            currentVerifiedDocument.setModifiedAt(LocalDateTime.now());

            currentVerifiedDocument.setModifiedBy(verifiedBy);

            employeeDocumentRepository.save(currentVerifiedDocument);
        }

        document.setVerified(true);

        document.setIsCurrent(true);

        document.setStatus(
                EmployeeDocument.DocumentStatus.VERIFIED
        );

        document.setRemarks(remarks);

        document.setModifiedAt(LocalDateTime.now());

        document.setModifiedBy(verifiedBy);

        EmployeeDocument savedDocument =
                employeeDocumentRepository.save(document);

        Employee employee = getEmployee(
                savedDocument.getEmployeeId(),
                savedDocument.getOrganizationId(),
                savedDocument.getBranchId()
        );

        emailServiceInterface.sendDocumentVerifiedEmail(
                employee.getEmail(),
                employee.getFirstName() + " " + employee.getLastName(),
                savedDocument.getDocumentType().name(),
                remarks
        );

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(savedDocument.getOrganizationId())
                        .branchId(savedDocument.getBranchId())
                        .performerId(verifiedBy)
                        .actionType("VERIFY")
                        .tableName("employee_document")
                        .recordId(savedDocument.getReferenceId())
                        .oldValues(Map.of(
                                "verified",
                                oldVerified != null
                                        ? oldVerified
                                        : false
                        ))
                        .newValues(Map.of(
                                "verified", true,
                                "isCurrent", true,
                                "remarks",
                                remarks != null
                                        ? remarks
                                        : ""
                        ))
                        .build()
        );

        notificationServiceInterface.createNotification(
                NotificationRequestDTO.builder()
                        .organizationId(savedDocument.getOrganizationId())
                        .branchId(savedDocument.getBranchId())
                        .employeeId(savedDocument.getEmployeeId())
                        .title("Document Verified")
                        .message(
                                savedDocument.getDocumentType().name()
                                        + " document verified successfully."
                        )
                        .createdBy(verifiedBy)
                        .build()
        );

//        Employee employee = getEmployee(
//                savedDocument.getEmployeeId(),
//                savedDocument.getOrganizationId(),
//                savedDocument.getBranchId()
//        );

        return EmployeeDocumentMapper.toResponse(
                savedDocument,
                employee
        );
    }

    @Override
    public EmployeeDocumentResponseDTO rejectDocument(
            UUID documentId,
            String remarks
    ) {

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        UUID rejectedBy =
                currentUserServiceInterface.getCurrentUserId();

        EmployeeDocument document =
                employeeDocumentRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                documentId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee document not found"
                                )
                        );

        if (Boolean.TRUE.equals(document.getVerified())) {

            throw new InvalidRequestException(
                    "Verified document cannot be rejected"
            );
        }

        document.setIsCurrent(false);

        document.setVerified(false);

        document.setStatus(
                EmployeeDocument.DocumentStatus.REJECTED
        );

        document.setRemarks(remarks);

        document.setModifiedAt(LocalDateTime.now());

        document.setModifiedBy(rejectedBy);

        EmployeeDocument rejectedDocument =
                employeeDocumentRepository.save(document);

        Employee employee = getEmployee(
                rejectedDocument.getEmployeeId(),
                rejectedDocument.getOrganizationId(),
                rejectedDocument.getBranchId()
        );

        emailServiceInterface.sendDocumentRejectedEmail(
                employee.getEmail(),
                employee.getFirstName() + " " + employee.getLastName(),
                rejectedDocument.getDocumentType().name(),
                remarks
        );

        System.out.println("Before Audit Log");

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(rejectedDocument.getOrganizationId())
                        .branchId(rejectedDocument.getBranchId())
                        .performerId(rejectedBy)
                        .actionType("REJECT")
                        .tableName("employee_document")
                        .recordId(rejectedDocument.getReferenceId())
                        .oldValues(Map.of(
                                "verified",
                                rejectedDocument.getVerified() != null
                                        ? rejectedDocument.getVerified()
                                        : false
                        ))
                        .newValues(Map.of(
                                "verified", false,
                                "isCurrent", false,
                                "remarks",
                                remarks != null
                                        ? remarks
                                        : ""
                        ))
                        .build()
        );

        System.out.println("After Audit Log");

        notificationServiceInterface.createNotification(
                NotificationRequestDTO.builder()
                        .organizationId(rejectedDocument.getOrganizationId())
                        .branchId(rejectedDocument.getBranchId())
                        .employeeId(rejectedDocument.getEmployeeId())
                        .title("Document Rejected")
                        .message(
                                rejectedDocument.getDocumentType().name()
                                        + " document rejected."
                        )
                        .createdBy(rejectedBy)
                        .build()
        );

//        Employee employee = getEmployee(
//                rejectedDocument.getEmployeeId(),
//                rejectedDocument.getOrganizationId(),
//                rejectedDocument.getBranchId()
//        );

        return EmployeeDocumentMapper.toResponse(
                rejectedDocument,
                employee
        );
    }

    @Override
    public EmployeeDocumentResponseDTO deleteDocument(
            UUID documentId
    ) {

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        UUID deletedBy =
                currentUserServiceInterface.getCurrentUserId();

        EmployeeDocument document =
                employeeDocumentRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                documentId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee document not found"
                                )
                        );

        document.setDeletedAt(LocalDateTime.now());

        document.setModifiedAt(LocalDateTime.now());

        document.setModifiedBy(deletedBy);

        EmployeeDocument deletedDocument =
                employeeDocumentRepository.save(document);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(deletedDocument.getOrganizationId())
                        .branchId(deletedDocument.getBranchId())
                        .performerId(deletedBy)
                        .actionType("DELETE")
                        .tableName("employee_document")
                        .recordId(deletedDocument.getReferenceId())
                        .oldValues(Map.of(
                                "documentType",
                                deletedDocument.getDocumentType().name()
                        ))
                        .newValues(Map.of(
                                "deletedAt",
                                deletedDocument.getDeletedAt().toString()
                        ))
                        .build()
        );

        notificationServiceInterface.createNotification(
                NotificationRequestDTO.builder()
                        .organizationId(deletedDocument.getOrganizationId())
                        .branchId(deletedDocument.getBranchId())
                        .employeeId(deletedDocument.getEmployeeId())
                        .title("Document Deleted")
                        .message(
                                deletedDocument.getDocumentType().name()
                                        + " document deleted successfully."
                        )
                        .createdBy(deletedBy)
                        .build()
        );

        Employee employee = getEmployee(
                deletedDocument.getEmployeeId(),
                deletedDocument.getOrganizationId(),
                deletedDocument.getBranchId()
        );

        return EmployeeDocumentMapper.toResponse(
                deletedDocument,
                employee
        );
    }

    private void validateRequest(
            EmployeeDocumentRequestDTO requestDTO
    ) {

        if (requestDTO.getEmployeeId() == null) {

            throw new InvalidRequestException(
                    "Employee id is required"
            );
        }

        if (requestDTO.getDocumentType() == null) {

            throw new InvalidRequestException(
                    "Document type is required"
            );
        }

        if (requestDTO.getDocumentName() == null
                || requestDTO.getDocumentName().isBlank()) {

            throw new InvalidRequestException(
                    "Document name is required"
            );
        }

        if (requestDTO.getIssueDate() != null
                && requestDTO.getExpiryDate() != null
                && requestDTO.getExpiryDate()
                .isBefore(requestDTO.getIssueDate())) {

            throw new InvalidRequestException(
                    "Expiry date cannot be before issue date"
            );
        }
    }

    private Employee getEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        return employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found"
                        )
                );
    }



    @Override
    public Resource previewDocument(
            UUID documentId
    ) {

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        EmployeeDocument document =
                employeeDocumentRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                documentId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee document not found"
                                )
                        );

        try {

            Path filePath = Paths
                    .get(document.getFilePath())
                    .normalize();

            Resource resource =
                    new UrlResource(filePath.toUri());

            if (!resource.exists()
                    || !resource.isReadable()) {

                throw new ResourceNotFoundException(
                        "Document file not found"
                );
            }

            return resource;

        } catch (MalformedURLException exception) {

            throw new InvalidRequestException(
                    "Invalid document file path"
            );
        }
    }

    @Override
    public List<EmployeeDocumentResponseDTO>
    bulkUpdateDocumentStatus(
            EmployeeDocumentBulkStatusUpdateRequestDTO requestDTO
    ) {

        UUID organizationId =
                currentUserServiceInterface
                        .getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface
                        .getCurrentBranchId();

        UUID currentUserId =
                currentUserServiceInterface
                        .getCurrentUserId();

        List<EmployeeDocumentResponseDTO> responses =
                new ArrayList<>();

        for (UUID documentId : requestDTO.getDocumentIds()) {

            EmployeeDocument document =
                    employeeDocumentRepository
                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    documentId,
                                    organizationId,
                                    branchId
                            )
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Employee document not found : "
                                                    + documentId
                                    )
                            );

            document.setRemarks(
                    requestDTO.getRemarks()
            );

            document.setModifiedAt(
                    LocalDateTime.now()
            );

            document.setModifiedBy(
                    currentUserId
            );

            if (requestDTO.getStatus()
                    == EmployeeDocument.DocumentStatus.VERIFIED) {

                document.setVerified(true);

                document.setIsCurrent(true);

                document.setStatus(
                        EmployeeDocument.DocumentStatus.VERIFIED
                );
            }

            else if (requestDTO.getStatus()
                    == EmployeeDocument.DocumentStatus.REJECTED) {

                document.setVerified(false);

                document.setIsCurrent(false);

                document.setStatus(
                        EmployeeDocument.DocumentStatus.REJECTED
                );
            }

            EmployeeDocument savedDocument =
                    employeeDocumentRepository.save(
                            document
                    );

            Employee employee =
                    getEmployee(
                            savedDocument.getEmployeeId(),
                            savedDocument.getOrganizationId(),
                            savedDocument.getBranchId()
                    );

            responses.add(
                    EmployeeDocumentMapper.toResponse(
                            savedDocument,
                            employee
                    )
            );
        }

        return responses;
    }


    @Override
    public List<EmployeeDocumentResponseDTO>
    bulkUploadDocuments(
            List<EmployeeDocumentRequestDTO> documentRequests,
            List<MultipartFile> files
    ) {

        if (documentRequests.size() != files.size()) {

            throw new InvalidRequestException(
                    "Documents count and files count must match"
            );
        }

        List<EmployeeDocumentResponseDTO> responses =
                new ArrayList<>();

        for (int i = 0; i < documentRequests.size(); i++) {

            responses.add(
                    createDocument(
                            documentRequests.get(i),
                            files.get(i)
                    )
            );
        }

        return responses;
    }
}
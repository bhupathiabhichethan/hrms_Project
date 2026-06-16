package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.EmployeeDocumentBulkStatusUpdateRequestDTO;
import com.hrms.hrms_backend.dto.request.EmployeeDocumentRequestDTO;
import com.hrms.hrms_backend.dto.response.EmployeeDocumentResponseDTO;
import com.hrms.hrms_backend.entity.EmployeeDocument;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface EmployeeDocumentServiceInterface {

    EmployeeDocumentResponseDTO createDocument(
            EmployeeDocumentRequestDTO requestDTO,
            MultipartFile file
    );

    List<EmployeeDocumentResponseDTO> getEmployeeDocuments(

            UUID employeeId,

            UUID organizationId,

            UUID branchId,

            EmployeeDocument.DocumentType documentType,

            String status
    );

    List<EmployeeDocumentResponseDTO> getCurrentEmployeeDocuments(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<EmployeeDocumentResponseDTO>
    getPendingDocumentVerifications();

    Resource downloadDocument(
            UUID documentId
    );

    Resource previewDocument(
            UUID documentId
    );

    EmployeeDocumentResponseDTO verifyDocument(
            UUID documentId,
            String remarks
    );

    EmployeeDocumentResponseDTO rejectDocument(
            UUID documentId,
            String remarks
    );

    EmployeeDocumentResponseDTO deleteDocument(
            UUID documentId
    );


    List<EmployeeDocumentResponseDTO> bulkUpdateDocumentStatus(
            EmployeeDocumentBulkStatusUpdateRequestDTO requestDTO
    );


    List<EmployeeDocumentResponseDTO> bulkUploadDocuments(
            List<EmployeeDocumentRequestDTO> documentRequests,
            List<MultipartFile> files
    );
}
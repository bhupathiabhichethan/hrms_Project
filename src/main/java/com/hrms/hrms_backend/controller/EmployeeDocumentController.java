package com.hrms.hrms_backend.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.hrms.hrms_backend.dto.request.EmployeeDocumentBulkStatusUpdateRequestDTO;
import com.hrms.hrms_backend.dto.request.EmployeeDocumentRequestDTO;
import com.hrms.hrms_backend.dto.request.EmployeeDocumentVerifyRequestDTO;
import com.hrms.hrms_backend.dto.response.EmployeeDocumentResponseDTO;
import com.hrms.hrms_backend.entity.EmployeeDocument;
import com.hrms.hrms_backend.service.interfaces.EmployeeDocumentServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/employee-documents")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('HR','ADMIN')")
public class EmployeeDocumentController {

    private final EmployeeDocumentServiceInterface employeeDocumentServiceInterface;

    @PostMapping(consumes = {"multipart/form-data"})
    public EmployeeDocumentResponseDTO createDocument(
            @RequestPart("document") String documentJson,
            @RequestPart("file") MultipartFile file
    ) {

        try {

            ObjectMapper objectMapper = new ObjectMapper();

            objectMapper.registerModule(new JavaTimeModule());

            EmployeeDocumentRequestDTO requestDTO =
                    objectMapper.readValue(
                            documentJson,
                            EmployeeDocumentRequestDTO.class
                    );

            return employeeDocumentServiceInterface.createDocument(
                    requestDTO,
                    file
            );

        } catch (Exception exception) {

            exception.printStackTrace();

            throw new RuntimeException(exception.getMessage());
        }
    }

    @GetMapping("/employee/{employeeId}")
    public List<EmployeeDocumentResponseDTO> getEmployeeDocuments(

            @PathVariable UUID employeeId,

            @RequestParam UUID organizationId,

            @RequestParam UUID branchId,

            @RequestParam(required = false)
            EmployeeDocument.DocumentType documentType,

            @RequestParam(required = false)
            String status
    ) {

        return employeeDocumentServiceInterface.getEmployeeDocuments(
                employeeId,
                organizationId,
                branchId,
                documentType,
                status
        );
    }

    @GetMapping("/employee/{employeeId}/current")
    public List<EmployeeDocumentResponseDTO> getCurrentEmployeeDocuments(
            @PathVariable UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return employeeDocumentServiceInterface.getCurrentEmployeeDocuments(
                employeeId,
                organizationId,
                branchId
        );
    }

    @PutMapping("/{documentId}/verify")
    public EmployeeDocumentResponseDTO verifyDocument(
            @PathVariable UUID documentId,
            @RequestBody EmployeeDocumentVerifyRequestDTO requestDTO
    ) {
        return employeeDocumentServiceInterface.verifyDocument(
                documentId,
                requestDTO.getRemarks()
        );
    }

    @PutMapping("/{documentId}/reject")
    public EmployeeDocumentResponseDTO rejectDocument(
            @PathVariable UUID documentId,
            @RequestBody EmployeeDocumentVerifyRequestDTO requestDTO
    ) {

        return employeeDocumentServiceInterface.rejectDocument(
                documentId,
                requestDTO.getRemarks()
        );
    }

    @DeleteMapping("/{documentId}")
    public EmployeeDocumentResponseDTO deleteDocument(
            @PathVariable UUID documentId
    ) {
        return employeeDocumentServiceInterface.deleteDocument(
                documentId
        );
    }

    @GetMapping("/{documentId}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable UUID documentId
    ) {

        Resource resource =
                employeeDocumentServiceInterface.downloadDocument(
                        documentId
                );

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" +
                                resource.getFilename() +
                                "\""
                )
                .body(resource);
    }



    @GetMapping("/{documentId}/preview")
    public ResponseEntity<Resource> previewDocument(
            @PathVariable UUID documentId
    ) {

        Resource resource =
                employeeDocumentServiceInterface
                        .previewDocument(documentId);

        String contentType =
                "application/octet-stream";

        try {

            contentType = Files.probeContentType(
                    resource.getFile().toPath()
            );

        } catch (Exception ignored) {
        }

        return ResponseEntity.ok()
                .contentType(
                        MediaType.parseMediaType(contentType)
                )
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\""
                                + resource.getFilename()
                                + "\""
                )
                .body(resource);
    }


    @PutMapping("/bulk-status")
    public List<EmployeeDocumentResponseDTO> bulkUpdateDocumentStatus(
            @RequestBody
            EmployeeDocumentBulkStatusUpdateRequestDTO requestDTO
    ) {

        return employeeDocumentServiceInterface
                .bulkUpdateDocumentStatus(
                        requestDTO
                );
    }

    @PostMapping(
            value = "/bulk-upload",
            consumes = {"multipart/form-data"}
    )
    public List<EmployeeDocumentResponseDTO> bulkUploadDocuments(
            @RequestPart("documents") String documentsJson,
            @RequestPart("files") List<MultipartFile> files
    ) {

        try {

            ObjectMapper objectMapper =
                    new ObjectMapper();

            objectMapper.registerModule(
                    new JavaTimeModule()
            );

            List<EmployeeDocumentRequestDTO> requests =
                    objectMapper.readValue(
                            documentsJson,
                            new TypeReference<List<EmployeeDocumentRequestDTO>>() {
                            }
                    );

            return employeeDocumentServiceInterface
                    .bulkUploadDocuments(
                            requests,
                            files
                    );

        } catch (Exception exception) {

            throw new RuntimeException(
                    exception.getMessage()
            );
        }
    }
}
package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDocumentBulkUploadRequestDTO {

    private List<EmployeeDocumentRequestDTO> documents;
}
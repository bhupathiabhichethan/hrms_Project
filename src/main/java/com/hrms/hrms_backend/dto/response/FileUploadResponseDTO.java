package com.hrms.hrms_backend.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileUploadResponseDTO {

    private String filePath;

    private String originalFileName;

    private String storedFileName;

    private String contentType;

    private Long fileSize;
}
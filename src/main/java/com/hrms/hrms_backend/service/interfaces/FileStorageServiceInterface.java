package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.response.FileUploadResponseDTO;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageServiceInterface {

    FileUploadResponseDTO uploadFile(
            MultipartFile file,
            String folderName
    );
}
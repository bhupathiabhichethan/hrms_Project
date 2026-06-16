package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.response.FileUploadResponseDTO;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.service.interfaces.FileStorageServiceInterface;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageServiceImplementation
        implements FileStorageServiceInterface {

    private static final long MAX_FILE_SIZE =
            5 * 1024 * 1024;

    private static final List<String> ALLOWED_CONTENT_TYPES =
            List.of(
                    "application/pdf",
                    "image/png",
                    "image/jpeg",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            );

    @Override
    public FileUploadResponseDTO uploadFile(
            MultipartFile file,
            String folderName
    ) {

        validateFile(file);

        try {

            String originalFileName =
                    StringUtils.cleanPath(
                            file.getOriginalFilename()
                    );

            String uniqueFileName =
                    UUID.randomUUID()
                            + "_"
                            + originalFileName;

            Path uploadPath =
                    Paths.get(
                            "uploads",
                            folderName
                    );

            if (!Files.exists(uploadPath)) {

                Files.createDirectories(uploadPath);
            }

            Path filePath =
                    uploadPath.resolve(uniqueFileName);

            Files.copy(
                    file.getInputStream(),
                    filePath
            );

            return FileUploadResponseDTO.builder()
                    .filePath(filePath.toString())
                    .originalFileName(originalFileName)
                    .storedFileName(uniqueFileName)
                    .contentType(file.getContentType())
                    .fileSize(file.getSize())
                    .build();

        } catch (IOException exception) {

            throw new RuntimeException(
                    "Failed to upload file"
            );
        }
    }

    private void validateFile(
            MultipartFile file
    ) {

        if (file == null || file.isEmpty()) {

            throw new InvalidRequestException(
                    "File is required"
            );
        }

        if (file.getSize() > MAX_FILE_SIZE) {

            throw new InvalidRequestException(
                    "File size must not exceed 5 MB"
            );
        }

        String contentType = file.getContentType();

        if (contentType == null
                || !ALLOWED_CONTENT_TYPES.contains(contentType)) {

            throw new InvalidRequestException(
                    "Invalid file type. Allowed types: PDF, PNG, JPG, JPEG, DOCX"
            );
        }

        String fileName =
                file.getOriginalFilename();

        if (fileName != null
                && fileName.contains("..")) {

            throw new InvalidRequestException(
                    "Invalid file name"
            );
        }
    }
}
package com.hrms.hrms_backend.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GenerateEmployeeCredentialsResponseDTO {

    private String email;

    private String temporaryPassword;

    private String message;
}
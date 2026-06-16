package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.AppUser;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponseDTO {

    private UUID userId;

    private UUID employeeId;

    private UUID organizationId;

    private UUID branchId;

    private String username;

    private String email;

    private AppUser.UserRole role;

    private String token;
}
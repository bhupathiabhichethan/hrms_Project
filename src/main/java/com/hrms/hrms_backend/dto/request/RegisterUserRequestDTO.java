package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.AppUser;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterUserRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private UUID employeeId;

    private String username;

    private String email;

    private String password;

    private AppUser.UserRole role;

    private UUID createdBy;
}
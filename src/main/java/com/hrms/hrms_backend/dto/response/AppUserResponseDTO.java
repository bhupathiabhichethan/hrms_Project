package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.AppUser;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;
//this is returned when registerUserRequestDTO is called
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppUserResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private UUID employeeId;

    private String username;

    private String email;

    private AppUser.UserRole role;

    private Boolean active;

    private LocalDateTime lastLogin;

    private LocalDateTime createdAt;
}
package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BootstrapAdminRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private String username;

    private String email;

    private String password;
}
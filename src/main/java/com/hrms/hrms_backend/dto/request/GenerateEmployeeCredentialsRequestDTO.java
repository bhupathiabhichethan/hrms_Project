package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.AppUser;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GenerateEmployeeCredentialsRequestDTO {

    private AppUser.UserRole role;
}
package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDocumentVerifyRequestDTO {

//    private UUID verifiedBy;

    private String remarks;
}
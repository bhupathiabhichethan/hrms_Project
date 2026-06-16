package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmergencyContactRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private UUID employeeId;

    private String contactName;

    private String relationship;

    private String phoneNumber;

    private String alternatePhone;

    private String address;

    private Boolean isPrimary;

//    private UUID createdBy;
}
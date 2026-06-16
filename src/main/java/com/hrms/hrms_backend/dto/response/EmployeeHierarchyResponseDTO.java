package com.hrms.hrms_backend.dto.response;

import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeHierarchyResponseDTO {

    private UUID referenceId;
    private String employeeCode;
    private String fullName;
    private String email;

    private UUID departmentId;
    private String departmentName;

    private UUID positionId;
    private String positionTitle;

    private UUID managerId;

    @Builder.Default
    private List<EmployeeHierarchyResponseDTO> subordinates = new ArrayList<>();
}
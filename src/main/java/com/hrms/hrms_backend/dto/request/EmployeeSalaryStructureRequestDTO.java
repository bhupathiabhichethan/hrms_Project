package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeSalaryStructureRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private UUID employeeId;

    private LocalDate effectiveFrom;

    private LocalDate effectiveTo;

    private UUID createdBy;

    private List<SalaryStructureComponentRequestDTO> components;
}
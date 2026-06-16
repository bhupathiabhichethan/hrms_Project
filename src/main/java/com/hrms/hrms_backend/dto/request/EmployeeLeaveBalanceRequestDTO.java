package com.hrms.hrms_backend.dto.request;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeLeaveBalanceRequestDTO {

    private UUID employeeId;
    private UUID leaveTypeId;
    private Integer year;
    private Double totalAllocated;
}
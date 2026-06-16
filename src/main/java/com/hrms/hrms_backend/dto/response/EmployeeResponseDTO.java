package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.Employee;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private String employeeCode;

    private String firstName;

    private String lastName;

    private String email;

    private String workEmail;

    private String phone;

    private Employee.GenderType gender;

    private LocalDate dateOfBirth;

    private LocalDate hireDate;

    private Employee.EmploymentType employmentType;

    private Employee.EmployeeStatus status;

    private UUID departmentId;

    private String departmentName;

    private String departmentCode;

    private UUID positionId;

    private String positionTitle;

    private String positionCode;

    private String jobTitle;

    private String jobCode;

    private UUID managerId;

    private String panLast4;

    private String aadharLast4;

    private String bankAccountLast4;

    private String bankName;

    private String accountHolderName;

    private String address;

    private String emergencyPhone;

    private String profilePhotoPath;

    private LocalDate effectiveStartDate;

    private LocalDate effectiveEndDate;

    private LocalDate probationEndDate;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;
}
//Not included
//panNumber
//aadharNumber
//bankAccountNumber
//panHash
//aadharHash
//bankAccountHash
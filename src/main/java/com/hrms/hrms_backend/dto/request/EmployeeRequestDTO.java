package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.Employee;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeRequestDTO {

//    @NotNull(message = "Organization ID is required")
//    private UUID organizationId;
//
//    @NotNull(message = "Branch ID is required")
//    private UUID branchId;

    @NotNull(message = "Onboarding ID is required")
    private UUID onboardingId;

    @NotBlank(message = "Employee code is required")
    private String employeeCode;

    @NotBlank(message = "First name is required")
    private String firstName;

    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter valid email")
    private String email;

    @Email(message = "Enter valid work email")
    private String workEmail;

    private String phone;

    private Employee.GenderType gender;

    private LocalDate dateOfBirth;

    @NotNull(message = "Hire date is required")
    private LocalDate hireDate;

    @NotNull(message = "Employment type is required")
    private Employee.EmploymentType employmentType;

    private Employee.EmployeeStatus status;

    private UUID departmentId;

    private UUID positionId;

    private UUID managerId;

    private String panNumber;

    private String aadharNumber;

    private String uanNumber;

    private String bankAccountNumber;

    private String bankIfscCode;

    private String bankName;

    private String accountHolderName;

    private String address;

    private String emergencyPhone;

    private String profilePhotoPath;

    private LocalDate effectiveStartDate;

    private LocalDate effectiveEndDate;

    private LocalDate probationEndDate;

    private UUID createdBy;
}
//panLast4
//panHash
//aadharLast4
//aadharHash
//bankAccountLast4
//bankAccountHash
//above dont come from the frontend
package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.EmployeeRequestDTO;
import com.hrms.hrms_backend.dto.response.EmployeeResponseDTO;
import com.hrms.hrms_backend.entity.Department;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.Job;
import com.hrms.hrms_backend.entity.Position;

public class EmployeeMapper {

    private EmployeeMapper() {
    }

    public static Employee toEntity(
            EmployeeRequestDTO dto
    ) {

        if (dto == null) {
            return null;
        }

        return Employee.builder()

                .employeeCode(dto.getEmployeeCode())

                .firstName(dto.getFirstName())

                .lastName(dto.getLastName())

                .email(dto.getEmail())

                .workEmail(dto.getWorkEmail())

                .phone(dto.getPhone())

                .gender(dto.getGender())

                .dateOfBirth(dto.getDateOfBirth())

                .hireDate(dto.getHireDate())

                .employmentType(dto.getEmploymentType())

                .status(dto.getStatus())

                .departmentId(dto.getDepartmentId())

                .positionId(dto.getPositionId())

                .managerId(dto.getManagerId())

                .panNumber(dto.getPanNumber())

                .aadharNumber(dto.getAadharNumber())

                .uanNumber(dto.getUanNumber())

                .bankAccountNumber(dto.getBankAccountNumber())

                .bankIfscCode(dto.getBankIfscCode())

                .bankName(dto.getBankName())

                .accountHolderName(dto.getAccountHolderName())

                .address(dto.getAddress())

                .emergencyPhone(dto.getEmergencyPhone())

                .profilePhotoPath(dto.getProfilePhotoPath())

                .effectiveStartDate(dto.getEffectiveStartDate())

                .effectiveEndDate(dto.getEffectiveEndDate())

                .probationEndDate(dto.getProbationEndDate())

                .build();
    }

    public static EmployeeResponseDTO toResponse(Employee employee) {
        return toResponse(employee, null, null, null);
    }

    public static EmployeeResponseDTO toResponse(
            Employee employee,
            Department department,
            Position position,
            Job job
    ) {

        if (employee == null) {
            return null;
        }

        return EmployeeResponseDTO.builder()

                .referenceId(employee.getReferenceId())

                .organizationId(employee.getOrganizationId())

                .branchId(employee.getBranchId())

                .employeeCode(employee.getEmployeeCode())

                .firstName(employee.getFirstName())

                .lastName(employee.getLastName())

                .email(employee.getEmail())

                .workEmail(employee.getWorkEmail())

                .phone(employee.getPhone())

                .gender(employee.getGender())

                .dateOfBirth(employee.getDateOfBirth())

                .hireDate(employee.getHireDate())

                .employmentType(employee.getEmploymentType())

                .status(employee.getStatus())

                .departmentId(employee.getDepartmentId())

                .departmentName(
                        department != null
                                ? department.getDepartmentName()
                                : null
                )

                .departmentCode(
                        department != null
                                ? department.getDepartmentCode()
                                : null
                )

                .positionId(employee.getPositionId())

                .positionTitle(
                        position != null
                                ? position.getPositionTitle()
                                : null
                )

                .positionCode(
                        position != null
                                ? position.getPositionCode()
                                : null
                )

                .jobTitle(
                        job != null
                                ? job.getJobTitle()
                                : null
                )

                .jobCode(
                        job != null
                                ? job.getJobCode()
                                : null
                )

                .managerId(employee.getManagerId())

                .panLast4(employee.getPanLast4())

                .aadharLast4(employee.getAadharLast4())

                .bankAccountLast4(employee.getBankAccountLast4())

                .bankName(employee.getBankName())

                .accountHolderName(employee.getAccountHolderName())

                .address(employee.getAddress())

                .emergencyPhone(employee.getEmergencyPhone())

                .profilePhotoPath(employee.getProfilePhotoPath())

                .effectiveStartDate(employee.getEffectiveStartDate())

                .effectiveEndDate(employee.getEffectiveEndDate())

                .probationEndDate(employee.getProbationEndDate())

                .createdAt(employee.getCreatedAt())

                .modifiedAt(employee.getModifiedAt())

                .build();
    }
}
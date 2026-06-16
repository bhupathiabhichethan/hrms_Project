package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.EmergencyContactRequestDTO;
import com.hrms.hrms_backend.dto.response.EmergencyContactResponseDTO;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.EmergencyContact;

public class EmergencyContactMapper {

    private EmergencyContactMapper() {
    }

    public static EmergencyContact toEntity(EmergencyContactRequestDTO dto) {
        return EmergencyContact.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .employeeId(dto.getEmployeeId())
                .contactName(dto.getContactName())
                .relationship(dto.getRelationship())
                .phoneNumber(dto.getPhoneNumber())
                .alternatePhone(dto.getAlternatePhone())
                .address(dto.getAddress())
                .isPrimary(dto.getIsPrimary())
//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static EmergencyContactResponseDTO toResponse(
            EmergencyContact contact,
            Employee employee
    ) {
        return EmergencyContactResponseDTO.builder()
                .referenceId(contact.getReferenceId())
                .organizationId(contact.getOrganizationId())
                .branchId(contact.getBranchId())
                .employeeId(contact.getEmployeeId())
                .employeeName(employee != null ? getFullName(employee) : null)
                .employeeCode(employee != null ? employee.getEmployeeCode() : null)
                .contactName(contact.getContactName())
                .relationship(contact.getRelationship())
                .phoneNumber(contact.getPhoneNumber())
                .alternatePhone(contact.getAlternatePhone())
                .address(contact.getAddress())
                .isPrimary(contact.getIsPrimary())
                .createdAt(contact.getCreatedAt())
                .modifiedAt(contact.getModifiedAt())
                .createdBy(contact.getCreatedBy())
                .modifiedBy(contact.getModifiedBy())
                .build();
    }

    private static String getFullName(Employee employee) {
        return employee.getLastName() == null
                ? employee.getFirstName()
                : employee.getFirstName() + " " + employee.getLastName();
    }
}
package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.response.ProfileUpdateResponseDTO;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.ProfileUpdateRequest;

public class ProfileUpdateMapper {

    private ProfileUpdateMapper() {
    }

    public static ProfileUpdateResponseDTO toResponse(
            ProfileUpdateRequest request,
            Employee employee
    ) {
        return ProfileUpdateResponseDTO.builder()
                .referenceId(request.getReferenceId())
                .organizationId(request.getOrganizationId())
                .branchId(request.getBranchId())
                .employeeId(request.getEmployeeId())
                .employeeName(employee != null ? getFullName(employee) : null)
                .employeeCode(employee != null ? employee.getEmployeeCode() : null)
                .requestedChanges(request.getRequestedChanges())
                .status(request.getStatus())
                .reviewedBy(request.getReviewedBy())
                .reviewerComments(request.getReviewerComments())
                .createdAt(request.getCreatedAt())
                .modifiedAt(request.getModifiedAt())
                .modifiedBy(request.getModifiedBy())
                .createdBy(request.getCreatedBy())
                .build();
    }

    private static String getFullName(Employee employee) {
        return employee.getLastName() == null
                ? employee.getFirstName()
                : employee.getFirstName() + " " + employee.getLastName();
    }
}
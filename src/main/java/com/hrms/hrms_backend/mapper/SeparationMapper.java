package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.response.SeparationResponseDTO;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.SeparationRequest;

public class SeparationMapper {

    private SeparationMapper() {
    }

    public static SeparationResponseDTO toResponse(
            SeparationRequest separationRequest,
            Employee employee
    ) {
        return SeparationResponseDTO.builder()
                .referenceId(separationRequest.getReferenceId())
                .organizationId(separationRequest.getOrganizationId())
                .branchId(separationRequest.getBranchId())
                .employeeId(separationRequest.getEmployeeId())
                .employeeName(employee != null ? getFullName(employee) : null)
                .employeeCode(employee != null ? employee.getEmployeeCode() : null)
                .separationType(separationRequest.getSeparationType())
                .resignationDate(separationRequest.getResignationDate())
                .requestedLastWorkingDate(separationRequest.getRequestedLastWorkingDate())
                .approvedLastWorkingDate(separationRequest.getApprovedLastWorkingDate())
                .reason(separationRequest.getReason())
                .status(separationRequest.getStatus())
                .managerId(separationRequest.getManagerId())
                .managerComments(separationRequest.getManagerComments())
                .managerReviewedAt(separationRequest.getManagerReviewedAt())
                .hrId(separationRequest.getHrId())
                .hrComments(separationRequest.getHrComments())
                .hrReviewedAt(separationRequest.getHrReviewedAt())
                .assetClearanceCompleted(separationRequest.getAssetClearanceCompleted())
                .finalSettlementCompleted(separationRequest.getFinalSettlementCompleted())
                .exitInterviewCompleted(separationRequest.getExitInterviewCompleted())
                .createdAt(separationRequest.getCreatedAt())
                .modifiedAt(separationRequest.getModifiedAt())
                .createdBy(
                        separationRequest.getCreatedBy()
                )

                .modifiedBy(
                        separationRequest.getModifiedBy()
                )
                .build();
    }

    private static String getFullName(Employee employee) {
        return employee.getLastName() == null
                ? employee.getFirstName()
                : employee.getFirstName() + " " + employee.getLastName();
    }
}
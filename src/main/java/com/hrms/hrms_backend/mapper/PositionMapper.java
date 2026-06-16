package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.PositionRequestDTO;
import com.hrms.hrms_backend.dto.response.PositionResponseDTO;
import com.hrms.hrms_backend.entity.Department;
import com.hrms.hrms_backend.entity.Job;
import com.hrms.hrms_backend.entity.Position;

public class PositionMapper {

    private PositionMapper() {
    }

    public static Position toEntity(
            PositionRequestDTO requestDTO
    ) {

        if (requestDTO == null) {
            return null;
        }

        return Position.builder()
                .departmentId(requestDTO.getDepartmentId())
                .jobId(requestDTO.getJobId())
                .positionTitle(requestDTO.getPositionTitle())
                .positionCode(requestDTO.getPositionCode())
                .reportsToPositionId(requestDTO.getReportsToPositionId())
                .headcount(requestDTO.getHeadcount())
                .description(requestDTO.getDescription())
                .build();
    }

    public static PositionResponseDTO toResponseDTO(
            Position position,
            Department department,
            Job job,
            Position reportsToPosition
    ) {

        if (position == null) {
            return null;
        }

        return PositionResponseDTO.builder()
                .referenceId(position.getReferenceId())

                .organizationId(position.getOrganizationId())

                .branchId(position.getBranchId())

                .departmentId(position.getDepartmentId())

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

                .jobId(position.getJobId())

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

                .positionTitle(position.getPositionTitle())

                .positionCode(position.getPositionCode())

                .reportsToPositionId(
                        position.getReportsToPositionId()
                )

                .reportsToPositionTitle(
                        reportsToPosition != null
                                ? reportsToPosition.getPositionTitle()
                                : null
                )

                .reportsToPositionCode(
                        reportsToPosition != null
                                ? reportsToPosition.getPositionCode()
                                : null
                )

                .headcount(position.getHeadcount())

                .description(position.getDescription())

                .createdAt(position.getCreatedAt())

                .createdBy(position.getCreatedBy())

                .modifiedAt(position.getModifiedAt())

                .modifiedBy(position.getModifiedBy())

                .build();
    }
}
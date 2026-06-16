package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.JobRequestDTO;
import com.hrms.hrms_backend.dto.response.JobResponseDTO;
import com.hrms.hrms_backend.entity.Job;

public class JobMapper {

    private JobMapper() {
    }

    public static Job toEntity(JobRequestDTO requestDTO) {

        if (requestDTO == null) {
            return null;
        }

        return Job.builder()
                .jobTitle(requestDTO.getJobTitle())
                .jobCode(requestDTO.getJobCode())
                .jobDescription(requestDTO.getJobDescription())
                .jobLevel(requestDTO.getJobLevel())
                .build();
    }

    public static JobResponseDTO toResponseDTO(Job job) {

        if (job == null) {
            return null;
        }

        return JobResponseDTO.builder()
                .referenceId(job.getReferenceId())
                .organizationId(job.getOrganizationId())
                .branchId(job.getBranchId())
                .jobTitle(job.getJobTitle())
                .jobCode(job.getJobCode())
                .jobDescription(job.getJobDescription())
                .jobLevel(job.getJobLevel())
                .createdAt(job.getCreatedAt())
                .createdBy(job.getCreatedBy())
                .modifiedAt(job.getModifiedAt())
                .modifiedBy(job.getModifiedBy())
                .build();
    }
}
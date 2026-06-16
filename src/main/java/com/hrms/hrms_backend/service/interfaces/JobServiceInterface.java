package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.JobRequestDTO;
import com.hrms.hrms_backend.dto.response.JobResponseDTO;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface JobServiceInterface {

    List<JobResponseDTO> createJobs(List<JobRequestDTO> requestDTOs);

    JobResponseDTO getJobById(UUID jobId, UUID organizationId, UUID branchId);

    Page<JobResponseDTO> getAllJobs(
            UUID organizationId,
            UUID branchId,
            int page,
            int size,
            String search,
            String sortBy
    );

    JobResponseDTO updateJob(UUID jobId, JobRequestDTO requestDTO);

    void deleteJob(UUID jobId, UUID organizationId, UUID branchId);
}
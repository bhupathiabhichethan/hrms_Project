package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.JobRequestDTO;
import com.hrms.hrms_backend.dto.response.JobResponseDTO;
import com.hrms.hrms_backend.service.interfaces.JobServiceInterface;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('HR','ADMIN')")
public class JobController {

    private final JobServiceInterface jobServiceInterface;

    @PostMapping
    public List<JobResponseDTO> createJobs(
            @Valid @RequestBody
            List<JobRequestDTO> requestDTOs
    ) {

        return jobServiceInterface.createJobs(
                requestDTOs
        );
    }

    @GetMapping("/{jobId}")
    public JobResponseDTO getJobById(
            @PathVariable UUID jobId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {

        return jobServiceInterface.getJobById(
                jobId,
                organizationId,
                branchId
        );
    }
    @GetMapping
    public Page<JobResponseDTO> getAllJobs(

            @RequestParam UUID organizationId,

            @RequestParam UUID branchId,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "")
            String search,

            @RequestParam(defaultValue = "jobTitle")
            String sortBy
    ) {

        return jobServiceInterface.getAllJobs(
                organizationId,
                branchId,
                page,
                size,
                search,
                sortBy
        );
    }

    @PutMapping("/{jobId}")
    public JobResponseDTO updateJob(
            @PathVariable UUID jobId,
            @Valid @RequestBody
            JobRequestDTO requestDTO
    ) {

        return jobServiceInterface.updateJob(
                jobId,
                requestDTO
        );
    }

    @DeleteMapping("/{jobId}")
    public String deleteJob(
            @PathVariable UUID jobId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {

        jobServiceInterface.deleteJob(
                jobId,
                organizationId,
                branchId
        );

        return "Job deleted successfully";
    }
}
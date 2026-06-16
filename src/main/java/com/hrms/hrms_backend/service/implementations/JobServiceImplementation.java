package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.JobRequestDTO;
import com.hrms.hrms_backend.dto.response.JobResponseDTO;
import com.hrms.hrms_backend.entity.Job;
import com.hrms.hrms_backend.exception.DuplicateResourceException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.JobMapper;
import com.hrms.hrms_backend.repository.JobRepository;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;
import com.hrms.hrms_backend.service.interfaces.JobServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Service
@RequiredArgsConstructor
public class JobServiceImplementation
        implements JobServiceInterface {

    private final JobRepository jobRepository;

    private final CurrentUserServiceInterface currentUserServiceInterface;

    @Override
    public List<JobResponseDTO> createJobs(
            List<JobRequestDTO> requestDTOs
    ) {

        UUID organizationId =
                currentUserServiceInterface
                        .getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface
                        .getCurrentBranchId();

        UUID createdBy =
                currentUserServiceInterface
                        .getCurrentUserId();

        List<Job> jobs =
                requestDTOs.stream()
                        .map(requestDTO -> {

                            boolean codeExists =
                                    jobRepository
                                            .existsByOrganizationIdAndBranchIdAndJobCodeAndDeletedAtIsNull(
                                                    organizationId,
                                                    branchId,
                                                    requestDTO.getJobCode()
                                            );

                            if (codeExists) {

                                throw new DuplicateResourceException(
                                        "Job code already exists in this branch: "
                                                + requestDTO.getJobCode()
                                );
                            }

                            boolean titleExists =
                                    jobRepository
                                            .existsByOrganizationIdAndBranchIdAndJobTitleIgnoreCaseAndDeletedAtIsNull(
                                                    organizationId,
                                                    branchId,
                                                    requestDTO.getJobTitle()
                                            );

                            if (titleExists) {

                                throw new DuplicateResourceException(
                                        "Job title already exists in this branch: "
                                                + requestDTO.getJobTitle()
                                );
                            }

                            Job job =
                                    JobMapper.toEntity(
                                            requestDTO
                                    );

                            job.setOrganizationId(
                                    organizationId
                            );

                            job.setBranchId(
                                    branchId
                            );

                            job.setCreatedBy(
                                    createdBy
                            );

                            job.setCreatedAt(
                                    LocalDateTime.now()
                            );

                            return job;

                        })
                        .toList();

        List<Job> savedJobs =
                jobRepository.saveAll(jobs);

        return savedJobs.stream()
                .map(JobMapper::toResponseDTO)
                .toList();
    }

    @Override
    public JobResponseDTO getJobById(
            UUID jobId,
            UUID organizationId,
            UUID branchId
    ) {

        Job job =
                jobRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                jobId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Job not found"
                                )
                        );

        return JobMapper.toResponseDTO(job);
    }

    @Override
    public Page<JobResponseDTO> getAllJobs(
            UUID organizationId,
            UUID branchId,
            int page,
            int size,
            String search,
            String sortBy
    ) {

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by(sortBy).ascending()
                );

        Page<Job> jobPage;

        if (search == null || search.isBlank()) {

            jobPage =
                    jobRepository
                            .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    organizationId,
                                    branchId,
                                    pageable
                            );

        } else {

            jobPage =
                    jobRepository
                            .findByOrganizationIdAndBranchIdAndDeletedAtIsNullAndJobTitleContainingIgnoreCaseOrJobCodeContainingIgnoreCase(
                                    organizationId,
                                    branchId,
                                    search,
                                    search,
                                    pageable
                            );
        }

        return jobPage.map(
                JobMapper::toResponseDTO
        );
    }

    @Override
    public JobResponseDTO updateJob(
            UUID jobId,
            JobRequestDTO requestDTO
    ) {

        UUID organizationId =
                currentUserServiceInterface
                        .getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface
                        .getCurrentBranchId();

        UUID modifiedBy =
                currentUserServiceInterface
                        .getCurrentUserId();

        Job job =
                jobRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                jobId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Job not found"
                                )
                        );

        boolean codeExists =
                jobRepository
                        .existsByOrganizationIdAndBranchIdAndJobCodeAndDeletedAtIsNull(
                                organizationId,
                                branchId,
                                requestDTO.getJobCode()
                        );

        if (codeExists
                && !job.getJobCode()
                .equals(requestDTO.getJobCode())) {

            throw new DuplicateResourceException(
                    "Job code already exists: "
                            + requestDTO.getJobCode()
            );
        }

        boolean titleExists =
                jobRepository
                        .existsByOrganizationIdAndBranchIdAndJobTitleIgnoreCaseAndDeletedAtIsNull(
                                organizationId,
                                branchId,
                                requestDTO.getJobTitle()
                        );

        if (titleExists
                && !job.getJobTitle()
                .equalsIgnoreCase(requestDTO.getJobTitle())) {

            throw new DuplicateResourceException(
                    "Job title already exists: "
                            + requestDTO.getJobTitle()
            );
        }

        job.setJobTitle(
                requestDTO.getJobTitle()
        );

        job.setJobCode(
                requestDTO.getJobCode()
        );

        job.setJobDescription(
                requestDTO.getJobDescription()
        );

        job.setJobLevel(
                requestDTO.getJobLevel()
        );

        job.setModifiedBy(
                modifiedBy
        );

        job.setModifiedAt(
                LocalDateTime.now()
        );

        Job updatedJob =
                jobRepository.save(job);

        return JobMapper.toResponseDTO(
                updatedJob
        );
    }

    @Override
    public void deleteJob(
            UUID jobId,
            UUID organizationId,
            UUID branchId
    ) {

        Job job =
                jobRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                jobId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Job not found"
                                )
                        );

        job.setDeletedAt(
                LocalDateTime.now()
        );

        jobRepository.save(job);
    }
}
package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.PositionRequestDTO;
import com.hrms.hrms_backend.dto.response.PositionResponseDTO;
import com.hrms.hrms_backend.entity.Department;
import com.hrms.hrms_backend.entity.Job;
import com.hrms.hrms_backend.entity.Position;
import com.hrms.hrms_backend.exception.DuplicateResourceException;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.PositionMapper;
import com.hrms.hrms_backend.repository.DepartmentRepository;
import com.hrms.hrms_backend.repository.JobRepository;
import com.hrms.hrms_backend.repository.PositionRepository;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;
import com.hrms.hrms_backend.service.interfaces.PositionServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PositionServiceImplementation
        implements PositionServiceInterface {

    private final PositionRepository positionRepository;

    private final DepartmentRepository departmentRepository;

    private final JobRepository jobRepository;

    private final CurrentUserServiceInterface currentUserServiceInterface;

    @Override
    public List<PositionResponseDTO> createPositions(
            List<PositionRequestDTO> requestDTOs
    ) {

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        UUID currentUserId =
                currentUserServiceInterface.getCurrentUserId();

        List<Position> positions = requestDTOs.stream()
                .map(requestDTO -> {

                    validateDepartment(
                            requestDTO.getDepartmentId(),
                            organizationId,
                            branchId
                    );

                    validateJob(
                            requestDTO.getJobId(),
                            organizationId,
                            branchId
                    );

                    if (requestDTO.getReportsToPositionId() != null) {

                        validateReportsToPosition(
                                requestDTO.getReportsToPositionId(),
                                organizationId,
                                branchId
                        );
                    }

                    boolean codeExists =
                            positionRepository
                                    .existsByOrganizationIdAndBranchIdAndPositionCodeAndDeletedAtIsNull(
                                            organizationId,
                                            branchId,
                                            requestDTO.getPositionCode()
                                    );

                    if (codeExists) {

                        throw new DuplicateResourceException(
                                "Position code already exists: "
                                        + requestDTO.getPositionCode()
                        );
                    }

                    boolean titleExists =
                            positionRepository
                                    .existsByOrganizationIdAndBranchIdAndPositionTitleIgnoreCaseAndDeletedAtIsNull(
                                            organizationId,
                                            branchId,
                                            requestDTO.getPositionTitle()
                                    );

                    if (titleExists) {

                        throw new DuplicateResourceException(
                                "Position title already exists: "
                                        + requestDTO.getPositionTitle()
                        );
                    }

                    Position position =
                            PositionMapper.toEntity(requestDTO);

                    position.setOrganizationId(
                            organizationId
                    );

                    position.setBranchId(
                            branchId
                    );

                    position.setCreatedBy(
                            currentUserId
                    );

                    return position;

                })
                .toList();

        List<Position> savedPositions =
                positionRepository.saveAll(positions);

        return savedPositions.stream()
                .map(this::buildPositionResponse)
                .toList();
    }

    @Override
    public PositionResponseDTO getPositionById(
            UUID positionId,
            UUID organizationId,
            UUID branchId
    ) {

        Position position =
                positionRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                positionId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Position not found"
                                )
                        );

        return buildPositionResponse(position);
    }

    @Override
    public Page<PositionResponseDTO> getAllPositions(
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

        Page<Position> positionPage;

        if (search == null || search.isBlank()) {

            positionPage =
                    positionRepository
                            .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    organizationId,
                                    branchId,
                                    pageable
                            );

        } else {

            positionPage =
                    positionRepository
                            .findByOrganizationIdAndBranchIdAndDeletedAtIsNullAndPositionTitleContainingIgnoreCaseOrPositionCodeContainingIgnoreCase(
                                    organizationId,
                                    branchId,
                                    search,
                                    search,
                                    pageable
                            );
        }

        return positionPage.map(
                this::buildPositionResponse
        );
    }

    @Override
    public PositionResponseDTO updatePosition(
            UUID positionId,
            PositionRequestDTO requestDTO
    ) {

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        UUID currentUserId =
                currentUserServiceInterface.getCurrentUserId();

        Position position =
                positionRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                positionId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Position not found"
                                )
                        );

        validateDepartment(
                requestDTO.getDepartmentId(),
                organizationId,
                branchId
        );

        validateJob(
                requestDTO.getJobId(),
                organizationId,
                branchId
        );

        if (requestDTO.getReportsToPositionId() != null) {

            if (requestDTO.getReportsToPositionId().equals(positionId)) {

                throw new InvalidRequestException(
                        "Position cannot report to itself"
                );
            }

            validateReportsToPosition(
                    requestDTO.getReportsToPositionId(),
                    organizationId,
                    branchId
            );
        }

        position.setDepartmentId(
                requestDTO.getDepartmentId()
        );

        position.setJobId(
                requestDTO.getJobId()
        );

        position.setPositionTitle(
                requestDTO.getPositionTitle()
        );

        position.setPositionCode(
                requestDTO.getPositionCode()
        );

        position.setReportsToPositionId(
                requestDTO.getReportsToPositionId()
        );

        position.setHeadcount(
                requestDTO.getHeadcount()
        );

        position.setDescription(
                requestDTO.getDescription()
        );

        position.setModifiedAt(
                LocalDateTime.now()
        );

        position.setModifiedBy(
                currentUserId
        );

        Position updatedPosition =
                positionRepository.save(position);

        return buildPositionResponse(
                updatedPosition
        );
    }

    @Override
    public void deletePosition(
            UUID positionId,
            UUID organizationId,
            UUID branchId
    ) {

        Position position =
                positionRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                positionId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Position not found"
                                )
                        );

        position.setDeletedAt(
                LocalDateTime.now()
        );

        positionRepository.save(position);
    }

    private void validateDepartment(
            UUID departmentId,
            UUID organizationId,
            UUID branchId
    ) {

        departmentRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        departmentId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Department not found"
                        )
                );
    }

    private void validateJob(
            UUID jobId,
            UUID organizationId,
            UUID branchId
    ) {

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
    }

    private void validateReportsToPosition(
            UUID reportsToPositionId,
            UUID organizationId,
            UUID branchId
    ) {

        positionRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        reportsToPositionId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Reports-to position not found"
                        )
                );
    }

    private PositionResponseDTO buildPositionResponse(
            Position position
    ) {

        Department department =
                position.getDepartmentId() == null
                        ? null
                        : departmentRepository
                        .findById(position.getDepartmentId())
                        .orElse(null);

        Job job =
                position.getJobId() == null
                        ? null
                        : jobRepository
                        .findById(position.getJobId())
                        .orElse(null);

        Position reportsToPosition =
                position.getReportsToPositionId() == null
                        ? null
                        : positionRepository
                        .findById(position.getReportsToPositionId())
                        .orElse(null);

        return PositionMapper.toResponseDTO(
                position,
                department,
                job,
                reportsToPosition
        );
    }
}
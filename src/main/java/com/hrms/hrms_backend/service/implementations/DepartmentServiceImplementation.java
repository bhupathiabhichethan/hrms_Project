package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.DepartmentRequestDTO;
import com.hrms.hrms_backend.dto.response.DepartmentResponseDTO;
import com.hrms.hrms_backend.entity.Department;
import com.hrms.hrms_backend.exception.DuplicateResourceException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.DepartmentMapper;
import com.hrms.hrms_backend.repository.DepartmentRepository;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;
import com.hrms.hrms_backend.service.interfaces.DepartmentServiceInterface;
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
public class DepartmentServiceImplementation
        implements DepartmentServiceInterface {

    private final DepartmentRepository departmentRepository;

    private final CurrentUserServiceInterface currentUserServiceInterface;

    @Override
    public List<DepartmentResponseDTO> createDepartments(
            List<DepartmentRequestDTO> requestDTOs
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

        List<Department> departments =
                requestDTOs.stream()
                        .map(requestDTO -> {

                            boolean exists =
                                    departmentRepository
                                            .existsByDepartmentCodeAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                                    requestDTO.getDepartmentCode(),
                                                    organizationId,
                                                    branchId
                                            );

                            if (exists) {

                                throw new DuplicateResourceException(
                                        "Department code already exists: "
                                                + requestDTO.getDepartmentCode()
                                );
                            }

                            Department department =
                                    DepartmentMapper.toEntity(
                                            requestDTO
                                    );

                            department.setOrganizationId(
                                    organizationId
                            );

                            department.setBranchId(
                                    branchId
                            );

                            department.setCreatedBy(
                                    createdBy
                            );

                            department.setCreatedAt(
                                    LocalDateTime.now()
                            );

                            return department;

                        })
                        .toList();

        List<Department> savedDepartments =
                departmentRepository.saveAll(departments);

        return savedDepartments.stream()
                .map(DepartmentMapper::toResponseDTO)
                .toList();
    }

    @Override
    public DepartmentResponseDTO getDepartmentById(
            UUID departmentId,
            UUID organizationId,
            UUID branchId
    ) {

        Department department =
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

        return DepartmentMapper.toResponseDTO(
                department
        );
    }

    @Override
    public Page<DepartmentResponseDTO> getAllDepartments(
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

        Page<Department> departmentPage;

        if (search == null || search.isBlank()) {

            departmentPage =
                    departmentRepository
                            .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    organizationId,
                                    branchId,
                                    pageable
                            );

        } else {

            departmentPage =
                    departmentRepository
                            .findByOrganizationIdAndBranchIdAndDeletedAtIsNullAndDepartmentNameContainingIgnoreCaseOrDepartmentCodeContainingIgnoreCase(
                                    organizationId,
                                    branchId,
                                    search,
                                    search,
                                    pageable
                            );
        }

        return departmentPage.map(
                DepartmentMapper::toResponseDTO
        );
    }

    @Override
    public DepartmentResponseDTO updateDepartment(
            UUID departmentId,
            DepartmentRequestDTO requestDTO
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

        Department department =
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

        boolean duplicateExists =
                departmentRepository
                        .existsByDepartmentCodeAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                requestDTO.getDepartmentCode(),
                                organizationId,
                                branchId
                        );

        if (duplicateExists
                && !department.getDepartmentCode()
                .equals(requestDTO.getDepartmentCode())) {

            throw new DuplicateResourceException(
                    "Department code already exists: "
                            + requestDTO.getDepartmentCode()
            );
        }

        department.setDepartmentName(
                requestDTO.getDepartmentName()
        );

        department.setDepartmentCode(
                requestDTO.getDepartmentCode()
        );

        department.setDescription(
                requestDTO.getDescription()
        );

        department.setParentDepartmentId(
                requestDTO.getParentDepartmentId()
        );

        department.setModifiedBy(
                modifiedBy
        );

        department.setModifiedAt(
                LocalDateTime.now()
        );

        Department updatedDepartment =
                departmentRepository.save(department);

        return DepartmentMapper.toResponseDTO(
                updatedDepartment
        );
    }

    @Override
    public void deleteDepartment(
            UUID departmentId,
            UUID organizationId,
            UUID branchId
    ) {

        Department department =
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

        department.setDeletedAt(
                LocalDateTime.now()
        );

        departmentRepository.save(department);
    }
}
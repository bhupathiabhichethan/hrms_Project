package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.AssetAssignmentRequestDTO;
import com.hrms.hrms_backend.dto.request.AssetRequestDTO;
import com.hrms.hrms_backend.dto.request.AssetReturnRequestDTO;
import com.hrms.hrms_backend.dto.request.AuditLogRequestDTO;
import com.hrms.hrms_backend.dto.response.AssetAssignmentResponseDTO;
import com.hrms.hrms_backend.dto.response.AssetDashboardResponseDTO;
import com.hrms.hrms_backend.dto.response.AssetResponseDTO;
import com.hrms.hrms_backend.entity.Asset;
import com.hrms.hrms_backend.entity.AssetAssignment;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.exception.DuplicateResourceException;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.AssetMapper;
import com.hrms.hrms_backend.repository.*;
import com.hrms.hrms_backend.service.interfaces.AssetServiceInterface;
import com.hrms.hrms_backend.service.interfaces.AuditLogServiceInterface;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;
import com.hrms.hrms_backend.service.interfaces.EmailServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.hrms.hrms_backend.entity.AssetReturnRequest;
import com.hrms.hrms_backend.dto.request.AssetReturnRequestCreateDTO;
import com.hrms.hrms_backend.dto.request.AssetReturnRequestApprovalDTO;
import com.hrms.hrms_backend.dto.response.AssetReturnRequestResponseDTO;

@Service
@RequiredArgsConstructor
public class AssetServiceImplementation implements AssetServiceInterface {

    private final AssetRepository assetRepository;
    private final AssetAssignmentRepository assetAssignmentRepository;
    private final EmployeeRepository employeeRepository;
    private final AuditLogServiceInterface auditLogServiceInterface;
    private final AssetReturnRequestRepository assetReturnRequestRepository;
    private final EmailServiceInterface emailServiceInterface;

    private final CurrentUserServiceInterface currentUserServiceInterface;

    private final AppUserRepository appUserRepository;

    @Override
    public List<AssetResponseDTO> createAssets(
            List<AssetRequestDTO> dtos
    ) {

        List<Asset> assets = dtos.stream()
                .map(dto -> Asset.builder()
                        .organizationId(dto.getOrganizationId())
                        .branchId(dto.getBranchId())
                        .assetCode(dto.getAssetCode())
                        .assetName(dto.getAssetName())
                        .assetType(dto.getAssetType())
                        .serialNumber(dto.getSerialNumber())
                        .purchaseDate(dto.getPurchaseDate())
                        .purchaseCost(dto.getPurchaseCost())
                        .status(dto.getStatus())
                        .condition(dto.getCondition())
                        .remarks(dto.getRemarks())
                        .createdBy(
                                currentUserServiceInterface.getCurrentUserId()
                        )
                        .build())
                .toList();

        return assetRepository.saveAll(assets)
                .stream()
                .map(AssetMapper::toAssetResponse)
                .toList();
    }

    @Override
    public List<AssetResponseDTO> getAssets(UUID organizationId, UUID branchId) {

        return assetRepository
                .findByOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                        organizationId,
                        branchId
                )
                .stream()
                .map(AssetMapper::toAssetResponse)
                .toList();
    }

    @Override
    public List<AssetResponseDTO> getAssetsByStatus(
            UUID organizationId,
            UUID branchId,
            Asset.AssetStatus status
    ) {

        return assetRepository
                .findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNullOrderByCreatedAtDesc(
                        organizationId,
                        branchId,
                        status
                )
                .stream()
                .map(AssetMapper::toAssetResponse)
                .toList();
    }

    @Override
    public List<AssetAssignmentResponseDTO> assignAssets(
            List<AssetAssignmentRequestDTO> requestDTOs
    ) {

        List<AssetAssignment> assignments = requestDTOs.stream()
                .map(dto -> {

                    Asset asset = assetRepository
                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    dto.getAssetId(),
                                    dto.getOrganizationId(),
                                    dto.getBranchId()
                            )
                            .orElseThrow(() ->
                                    new ResourceNotFoundException("Asset not found")
                            );

                    Employee employee = employeeRepository
                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    dto.getEmployeeId(),
                                    dto.getOrganizationId(),
                                    dto.getBranchId()
                            )
                            .orElseThrow(() ->
                                    new ResourceNotFoundException("Employee not found")
                            );

                    if (employee.getStatus() != Employee.EmployeeStatus.ACTIVE) {

                        throw new InvalidRequestException(
                                "Assets can only be assigned to active employees"
                        );
                    }

                    asset.setStatus(Asset.AssetStatus.ASSIGNED);
                    assetRepository.save(asset);

                    AssetAssignment assignment =
                            AssetMapper.toAssetAssignmentEntity(dto);

                    assignment.setCreatedBy(
                            currentUserServiceInterface.getCurrentUserId()
                    );

                    return assignment;
                })
                .toList();

        return assetAssignmentRepository.saveAll(assignments)
                .stream()
                .map(assignment -> {

                    Asset asset = assetRepository
                            .findById(assignment.getAssetId())
                            .orElse(null);

                    Employee employee = employeeRepository
                            .findById(assignment.getEmployeeId())
                            .orElse(null);

                    if (asset != null && employee != null) {

                        String employeeName =
                                employee.getFirstName()
                                        + (
                                        employee.getLastName() != null
                                                ? " " + employee.getLastName()
                                                : ""
                                );

                        emailServiceInterface.sendAssetAssignedEmail(
                                employee.getEmail(),
                                employeeName,
                                asset.getAssetName(),
                                asset.getAssetCode()
                        );
                    }

                    return AssetMapper.toAssetAssignmentResponse(
                            assignment,
                            asset,
                            employee
                    );
                })
                .toList();
    }
    @Override
    public AssetAssignmentResponseDTO returnAsset(
            UUID assignmentId,
            UUID organizationId,
            UUID branchId,
            AssetReturnRequestDTO requestDTO
    ) {

        AssetAssignment assignment = assetAssignmentRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        assignmentId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Asset assignment not found"));

        if (assignment.getStatus() != Asset.AssetStatus.ASSIGNED) {
            throw new InvalidRequestException("Only assigned asset can be returned");
        }

        Asset asset = getAsset(
                assignment.getAssetId(),
                organizationId,
                branchId
        );

        Employee employee = getEmployee(
                assignment.getEmployeeId(),
                organizationId,
                branchId
        );

        assignment.setActualReturnDate(
                requestDTO.getActualReturnDate() != null
                        ? requestDTO.getActualReturnDate()
                        : LocalDate.now()
        );
        assignment.setReturnedCondition(requestDTO.getReturnedCondition());
        assignment.setStatus(Asset.AssetStatus.RETURNED);
        assignment.setRemarks(requestDTO.getRemarks());
        assignment.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        AssetAssignment updatedAssignment = assetAssignmentRepository.save(assignment);

        asset.setStatus(Asset.AssetStatus.AVAILABLE);

        if (requestDTO.getReturnedCondition() != null) {
            asset.setCondition(requestDTO.getReturnedCondition());

            if (requestDTO.getReturnedCondition() == Asset.AssetCondition.DAMAGED) {
                asset.setStatus(Asset.AssetStatus.DAMAGED);
            }
        }

        asset.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );
        assetRepository.save(asset);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(updatedAssignment.getOrganizationId())
                        .branchId(updatedAssignment.getBranchId())
                        .performerId(
                                currentUserServiceInterface.getCurrentUserId()
                        )
                        .actionType("RETURN")
                        .tableName("asset_assignment")
                        .recordId(updatedAssignment.getReferenceId())
                        .oldValues(Map.of(
                                "status", "ASSIGNED"
                        ))
                        .newValues(Map.of(
                                "status", updatedAssignment.getStatus().name(),
                                "actualReturnDate", updatedAssignment.getActualReturnDate().toString(),
                                "returnedCondition", updatedAssignment.getReturnedCondition() != null
                                        ? updatedAssignment.getReturnedCondition().name()
                                        : ""
                        ))
                        .build()
        );

        return AssetMapper.toAssetAssignmentResponse(
                updatedAssignment,
                asset,
                employee
        );
    }

    @Override
    public List<AssetAssignmentResponseDTO> getEmployeeAssetAssignments(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        Employee employee = getEmployee(employeeId, organizationId, branchId);

        return assetAssignmentRepository
                .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(assignment -> {

                    Asset asset = assetRepository
                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    assignment.getAssetId(),
                                    organizationId,
                                    branchId
                            )
                            .orElse(null);

                    return AssetMapper.toAssetAssignmentResponse(
                            assignment,
                            asset,
                            employee
                    );
                })
                .toList();
    }

    private void validateAssetRequest(AssetRequestDTO requestDTO) {

        if (requestDTO.getOrganizationId() == null) {
            throw new InvalidRequestException("Organization id is required");
        }

        if (requestDTO.getBranchId() == null) {
            throw new InvalidRequestException("Branch id is required");
        }

        if (requestDTO.getAssetCode() == null || requestDTO.getAssetCode().isBlank()) {
            throw new InvalidRequestException("Asset code is required");
        }

        if (requestDTO.getAssetName() == null || requestDTO.getAssetName().isBlank()) {
            throw new InvalidRequestException("Asset name is required");
        }

        if (requestDTO.getAssetType() == null || requestDTO.getAssetType().isBlank()) {
            throw new InvalidRequestException("Asset type is required");
        }
    }

    private void validateAssignmentRequest(AssetAssignmentRequestDTO requestDTO) {

        if (requestDTO.getOrganizationId() == null) {
            throw new InvalidRequestException("Organization id is required");
        }

        if (requestDTO.getBranchId() == null) {
            throw new InvalidRequestException("Branch id is required");
        }

        if (requestDTO.getAssetId() == null) {
            throw new InvalidRequestException("Asset id is required");
        }

        if (requestDTO.getEmployeeId() == null) {
            throw new InvalidRequestException("Employee id is required");
        }
    }

    private Asset getAsset(UUID assetId, UUID organizationId, UUID branchId) {

        return assetRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        assetId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Asset not found"));
    }

    private Employee getEmployee(UUID employeeId, UUID organizationId, UUID branchId) {

        return employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
    }

    @Override
    public AssetDashboardResponseDTO getAssetDashboard(
            UUID organizationId,
            UUID branchId
    ) {

        List<Asset> assets =
                assetRepository
                        .findByOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                                organizationId,
                                branchId
                        );

        List<AssetAssignment> assignments =
                assetAssignmentRepository.findAll();

        long totalAssets = assets.size();

        long availableAssets =
                assets.stream()
                        .filter(asset ->
                                asset.getStatus()
                                        == Asset.AssetStatus.AVAILABLE
                        )
                        .count();

        long assignedAssets =
                assets.stream()
                        .filter(asset ->
                                asset.getStatus()
                                        == Asset.AssetStatus.ASSIGNED
                        )
                        .count();

        long returnedAssets =
                assets.stream()
                        .filter(asset ->
                                asset.getStatus()
                                        == Asset.AssetStatus.RETURNED
                        )
                        .count();

        long damagedAssets =
                assets.stream()
                        .filter(asset ->
                                asset.getStatus()
                                        == Asset.AssetStatus.DAMAGED
                        )
                        .count();

        long lostAssets =
                assets.stream()
                        .filter(asset ->
                                asset.getStatus()
                                        == Asset.AssetStatus.LOST
                        )
                        .count();

        long retiredAssets =
                assets.stream()
                        .filter(asset ->
                                asset.getStatus()
                                        == Asset.AssetStatus.RETIRED
                        )
                        .count();

        long assetsAssignedToday =
                assignments.stream()
                        .filter(assignment ->
                                assignment.getAssignedDate() != null
                                        && assignment.getAssignedDate()
                                        .equals(LocalDate.now())
                        )
                        .count();

        long assetsReturnedToday =
                assignments.stream()
                        .filter(assignment ->
                                assignment.getActualReturnDate() != null
                                        && assignment.getActualReturnDate()
                                        .equals(LocalDate.now())
                        )
                        .count();

        BigDecimal totalAssetValue =
                assets.stream()
                        .map(asset ->
                                asset.getPurchaseCost() != null
                                        ? asset.getPurchaseCost()
                                        : BigDecimal.ZERO
                        )
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        return AssetDashboardResponseDTO.builder()

                .totalAssets(totalAssets)

                .availableAssets(availableAssets)

                .assignedAssets(assignedAssets)

                .returnedAssets(returnedAssets)

                .damagedAssets(damagedAssets)

                .lostAssets(lostAssets)

                .retiredAssets(retiredAssets)

                .assetsAssignedToday(assetsAssignedToday)

                .assetsReturnedToday(assetsReturnedToday)

                .totalAssetValue(totalAssetValue)

                .build();
    }

    @Override
    public AssetReturnRequestResponseDTO createReturnRequest(
            AssetReturnRequestCreateDTO dto
    ) {

        Asset asset = getAsset(
                dto.getAssetId(),
                dto.getOrganizationId(),
                dto.getBranchId()
        );

        Employee employee = getEmployee(
                dto.getEmployeeId(),
                dto.getOrganizationId(),
                dto.getBranchId()
        );

        AssetAssignment assignment =
                assetAssignmentRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                dto.getAssignmentId(),
                                dto.getOrganizationId(),
                                dto.getBranchId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Asset assignment not found"
                                )
                        );

        if (assignment.getStatus()
                != Asset.AssetStatus.ASSIGNED) {

            throw new InvalidRequestException(
                    "Only assigned assets can be returned"
            );
        }

        AssetReturnRequest request =
                AssetMapper.toAssetReturnRequestEntity(dto);

        request.setCreatedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        AssetReturnRequest saved =
                assetReturnRequestRepository.save(request);

        String employeeName =
                employee.getFirstName()
                        + (
                        employee.getLastName() != null
                                ? " " + employee.getLastName()
                                : ""
                );

        appUserRepository.findAll()
                .stream()
                .filter(user ->
                        user.getRole().name().equals("HR")
                )
                .forEach(hr ->

                        emailServiceInterface
                                .sendAssetReturnRequestSubmittedEmail(
                                        hr.getEmail(),
                                        employeeName,
                                        asset.getAssetName(),
                                        saved.getRequestedReturnDate().toString()
                                )
                );

        return AssetMapper.toAssetReturnRequestResponse(
                saved,
                asset,
                employee
        );
    }

    @Override
    public List<AssetReturnRequestResponseDTO> getEmployeeReturnRequests(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        Employee employee =
                getEmployee(
                        employeeId,
                        organizationId,
                        branchId
                );

        return assetReturnRequestRepository
                .findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(request -> {

                    Asset asset =
                            assetRepository
                                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                            request.getAssetId(),
                                            organizationId,
                                            branchId
                                    )
                                    .orElse(null);

                    return AssetMapper.toAssetReturnRequestResponse(
                            request,
                            asset,
                            employee
                    );
                })
                .toList();
    }
    @Override
    public List<AssetReturnRequestResponseDTO> getReturnRequests(
            UUID organizationId,
            UUID branchId
    ) {

        return assetReturnRequestRepository
                .findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .map(request -> {

                    Asset asset =
                            assetRepository
                                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                            request.getAssetId(),
                                            organizationId,
                                            branchId
                                    )
                                    .orElse(null);

                    Employee employee =
                            employeeRepository
                                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                            request.getEmployeeId(),
                                            organizationId,
                                            branchId
                                    )
                                    .orElse(null);

                    return AssetMapper.toAssetReturnRequestResponse(
                            request,
                            asset,
                            employee
                    );
                })
                .toList();
    }
    @Override
    public List<AssetReturnRequestResponseDTO>
    getPendingReturnRequests(
            UUID organizationId,
            UUID branchId
    ) {

        return assetReturnRequestRepository
                .findAllByStatusAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        AssetReturnRequest.ReturnRequestStatus.PENDING,
                        organizationId,
                        branchId
                )
                .stream()
                .map(request -> {

                    Asset asset =
                            assetRepository
                                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                            request.getAssetId(),
                                            organizationId,
                                            branchId
                                    )
                                    .orElse(null);

                    Employee employee =
                            employeeRepository
                                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                            request.getEmployeeId(),
                                            organizationId,
                                            branchId
                                    )
                                    .orElse(null);

                    return AssetMapper.toAssetReturnRequestResponse(
                            request,
                            asset,
                            employee
                    );
                })
                .toList();
    }
    @Override
    public AssetReturnRequestResponseDTO approveReturnRequest(
            UUID requestId,
            UUID organizationId,
            UUID branchId,
            AssetReturnRequestApprovalDTO dto
    ) {

        AssetReturnRequest request =
                assetReturnRequestRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                requestId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Return request not found"
                                )
                        );

        if (request.getStatus()
                != AssetReturnRequest.ReturnRequestStatus.PENDING) {

            throw new InvalidRequestException(
                    "Only pending requests can be approved"
            );
        }

        request.setStatus(
                AssetReturnRequest.ReturnRequestStatus.APPROVED
        );

        request.setHrRemarks(dto.getHrRemarks());

        request.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        AssetReturnRequest updated =
                assetReturnRequestRepository.save(request);

        Asset asset =
                getAsset(
                        updated.getAssetId(),
                        organizationId,
                        branchId
                );

        Employee employee =
                getEmployee(
                        updated.getEmployeeId(),
                        organizationId,
                        branchId
                );

        String employeeName =
                employee.getFirstName()
                        + (
                        employee.getLastName() != null
                                ? " " + employee.getLastName()
                                : ""
                );

        emailServiceInterface.sendAssetReturnApprovedEmail(
                employee.getEmail(),
                employeeName,
                asset.getAssetName()
        );

        return AssetMapper.toAssetReturnRequestResponse(
                updated,
                asset,
                employee
        );
    }
    @Override
    public AssetReturnRequestResponseDTO rejectReturnRequest(
            UUID requestId,
            UUID organizationId,
            UUID branchId,
            AssetReturnRequestApprovalDTO dto
    ) {

        AssetReturnRequest request =
                assetReturnRequestRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                requestId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Return request not found"
                                )
                        );

        if (request.getStatus()
                != AssetReturnRequest.ReturnRequestStatus.PENDING) {

            throw new InvalidRequestException(
                    "Only pending requests can be rejected"
            );
        }

        request.setStatus(
                AssetReturnRequest.ReturnRequestStatus.REJECTED
        );

        request.setHrRemarks(dto.getHrRemarks());

        request.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        AssetReturnRequest updated =
                assetReturnRequestRepository.save(request);

        Asset asset =
                getAsset(
                        updated.getAssetId(),
                        organizationId,
                        branchId
                );

        Employee employee =
                getEmployee(
                        updated.getEmployeeId(),
                        organizationId,
                        branchId
                );

        String employeeName =
                employee.getFirstName()
                        + (
                        employee.getLastName() != null
                                ? " " + employee.getLastName()
                                : ""
                );

        emailServiceInterface.sendAssetReturnRejectedEmail(
                employee.getEmail(),
                employeeName,
                asset.getAssetName(),
                updated.getHrRemarks()
        );

        return AssetMapper.toAssetReturnRequestResponse(
                updated,
                asset,
                employee
        );
    }
    @Override
    public AssetAssignmentResponseDTO completeReturnRequest(
            UUID requestId,
            UUID organizationId,
            UUID branchId,
            AssetReturnRequestDTO dto
    ) {

        AssetReturnRequest request =
                assetReturnRequestRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                requestId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Return request not found"
                                )
                        );

        if (request.getStatus()
                != AssetReturnRequest.ReturnRequestStatus.APPROVED) {

            throw new InvalidRequestException(
                    "Request must be approved before completion"
            );
        }

        AssetAssignmentResponseDTO response =
                returnAsset(
                        request.getAssignmentId(),
                        organizationId,
                        branchId,
                        dto
                );

        request.setStatus(
                AssetReturnRequest.ReturnRequestStatus.COMPLETED
        );

        request.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        assetReturnRequestRepository.save(request);


        Asset asset =
                getAsset(
                        request.getAssetId(),
                        organizationId,
                        branchId
                );

        Employee employee =
                getEmployee(
                        request.getEmployeeId(),
                        organizationId,
                        branchId
                );

        String employeeName =
                employee.getFirstName()
                        + (
                        employee.getLastName() != null
                                ? " " + employee.getLastName()
                                : ""
                );

        emailServiceInterface.sendAssetReturnCompletedEmail(
                employee.getEmail(),
                employeeName,
                asset.getAssetName()
        );

        return response;
    }
}
package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.SeparationResponseDTO;
import com.hrms.hrms_backend.entity.Asset;
import com.hrms.hrms_backend.entity.AssetAssignment;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.SeparationRequest;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.SeparationMapper;
import com.hrms.hrms_backend.repository.AppUserRepository;
import com.hrms.hrms_backend.repository.AssetAssignmentRepository;
import com.hrms.hrms_backend.repository.EmployeeRepository;
import com.hrms.hrms_backend.repository.SeparationRepository;
import com.hrms.hrms_backend.service.interfaces.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import com.hrms.hrms_backend.dto.response.SeparationDashboardResponseDTO;

@Service
@RequiredArgsConstructor
public class SeparationServiceImplementation implements SeparationServiceInterface {

    private final SeparationRepository separationRepository;
    private final EmployeeRepository employeeRepository;
    private final CurrentUserServiceInterface currentUserServiceInterface;
    private final AuditLogServiceInterface auditLogServiceInterface;
    private final NotificationServiceInterface notificationServiceInterface;
    private final AssetAssignmentRepository assetAssignmentRepository;
    private final AppUserRepository appUserRepository;
    private final EmailServiceInterface emailServiceInterface;

    @Override
    public SeparationResponseDTO createMySeparationRequest(SeparationRequestDTO requestDTO) {

        UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();
        UUID userId = currentUserServiceInterface.getCurrentUserId();

        validateCreateRequest(requestDTO);

        Employee employee = getEmployee(employeeId, organizationId, branchId);

        List<SeparationRequest.SeparationStatus> activeStatuses =
                List.of(
                        SeparationRequest.SeparationStatus.REQUESTED,
                        SeparationRequest.SeparationStatus.MANAGER_APPROVED,
                        SeparationRequest.SeparationStatus.HR_APPROVED
                );

        Optional<SeparationRequest> existingRequest =
                separationRepository
                        .findFirstByEmployeeIdAndStatusInAndDeletedAtIsNull(
                                employee.getReferenceId(),
                                activeStatuses
                        );

        if (existingRequest.isPresent()) {

            throw new InvalidRequestException(
                    "Active separation request already exists"
            );
        }

        SeparationRequest separationRequest = SeparationRequest.builder()
                .organizationId(organizationId)
                .branchId(branchId)
                .employeeId(employeeId)
                .separationType(requestDTO.getSeparationType())
                .resignationDate(requestDTO.getResignationDate())
                .requestedLastWorkingDate(requestDTO.getRequestedLastWorkingDate())
                .reason(requestDTO.getReason())
                .status(SeparationRequest.SeparationStatus.REQUESTED)
                .managerId(employee.getManagerId())
                .createdBy(userId)
                .build();

        SeparationRequest savedRequest = separationRepository.save(separationRequest);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .performerId(userId)
                        .actionType("CREATE")
                        .tableName("separation_request")
                        .recordId(savedRequest.getReferenceId())
                        .oldValues(Map.of())
                        .newValues(Map.of(
                                "employeeId", employeeId.toString(),
                                "separationType", savedRequest.getSeparationType().name(),
                                "status", savedRequest.getStatus().name(),
                                "requestedLastWorkingDate", savedRequest.getRequestedLastWorkingDate().toString()
                        ))
                        .build()
        );

        if (employee.getManagerId() != null) {
            notificationServiceInterface.createNotification(
                    NotificationRequestDTO.builder()
                            .organizationId(organizationId)
                            .branchId(branchId)
                            .employeeId(employee.getManagerId())
                            .title("New Separation Request")
                            .message(getFullName(employee) + " submitted a separation request.")
                            .createdBy(userId)
                            .build()
            );
        }

        Employee manager =
                getEmployee(
                        employee.getManagerId(),
                        organizationId,
                        branchId
                );

        emailServiceInterface.sendSeparationRequestSubmittedEmail(
                manager.getEmail(),
                getFullName(employee),
                savedRequest.getSeparationType().name(),
                savedRequest.getRequestedLastWorkingDate().toString()
        );

        return SeparationMapper.toResponse(savedRequest, employee);
    }

    @Override
    public List<SeparationResponseDTO> getMySeparationRequests() {

        UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        Employee employee = getEmployee(employeeId, organizationId, branchId);

        return separationRepository
                .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(request -> SeparationMapper.toResponse(request, employee))
                .toList();
    }

    @Override
    public List<SeparationResponseDTO> getPendingManagerSeparationRequests() {

        UUID managerId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        return separationRepository
                .findByManagerIdAndOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNullOrderByCreatedAtDesc(
                        managerId,
                        organizationId,
                        branchId,
                        SeparationRequest.SeparationStatus.REQUESTED
                )
                .stream()
                .map(request -> {
                    Employee employee = getEmployee(
                            request.getEmployeeId(),
                            organizationId,
                            branchId
                    );
                    return SeparationMapper.toResponse(request, employee);
                })
                .toList();
    }

    @Override
    public SeparationResponseDTO managerApproveSeparation(
            UUID requestId,
            SeparationReviewRequestDTO requestDTO
    ) {

        UUID managerId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        SeparationRequest request = getSeparationRequest(
                requestId,
                organizationId,
                branchId
        );



        if (request.getStatus() != SeparationRequest.SeparationStatus.REQUESTED) {
            throw new InvalidRequestException("Only requested separation can be manager approved");
        }

        if (request.getManagerId() == null || !request.getManagerId().equals(managerId)) {
            throw new InvalidRequestException("Only employee manager can approve this separation request");
        }

        request.setStatus(SeparationRequest.SeparationStatus.MANAGER_APPROVED);
        request.setApprovedLastWorkingDate(requestDTO.getApprovedLastWorkingDate());
        request.setManagerComments(requestDTO.getComments());
        request.setManagerReviewedAt(LocalDateTime.now());
        request.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        SeparationRequest updatedRequest = separationRepository.save(request);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .performerId(managerId)
                        .actionType("MANAGER_APPROVE")
                        .tableName("separation_request")
                        .recordId(updatedRequest.getReferenceId())
                        .oldValues(Map.of("status", "REQUESTED"))
                        .newValues(Map.of(
                                "status", updatedRequest.getStatus().name(),
                                "managerComments", safe(requestDTO.getComments())
                        ))
                        .build()
        );

        Employee employee = getEmployee(updatedRequest.getEmployeeId(), organizationId, branchId);

        notificationServiceInterface.createNotification(
                NotificationRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .employeeId(employee.getReferenceId())
                        .title("Separation Manager Approved")
                        .message("Your separation request has been approved by your manager.")
                        .createdBy(managerId)
                        .build()
        );

        emailServiceInterface.sendSeparationManagerApprovedEmail(
                employee.getEmail(),
                getFullName(employee),
                updatedRequest.getApprovedLastWorkingDate().toString()
        );

        return SeparationMapper.toResponse(updatedRequest, employee);
    }

    @Override
    public SeparationResponseDTO managerRejectSeparation(
            UUID requestId,
            SeparationReviewRequestDTO requestDTO
    ) {

        UUID managerId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        SeparationRequest request = getSeparationRequest(
                requestId,
                organizationId,
                branchId
        );

        if (request.getStatus() != SeparationRequest.SeparationStatus.REQUESTED) {
            throw new InvalidRequestException("Only requested separation can be rejected");
        }

        if (request.getManagerId() == null || !request.getManagerId().equals(managerId)) {
            throw new InvalidRequestException("Only employee manager can reject this separation request");
        }

        request.setStatus(SeparationRequest.SeparationStatus.REJECTED);
        request.setManagerComments(requestDTO.getComments());
        request.setManagerReviewedAt(LocalDateTime.now());
        request.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        SeparationRequest updatedRequest = separationRepository.save(request);

        Employee employee = getEmployee(updatedRequest.getEmployeeId(), organizationId, branchId);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .performerId(managerId)
                        .actionType("MANAGER_REJECT")
                        .tableName("separation_request")
                        .recordId(updatedRequest.getReferenceId())
                        .oldValues(Map.of("status", "REQUESTED"))
                        .newValues(Map.of(
                                "status", updatedRequest.getStatus().name(),
                                "managerComments", safe(requestDTO.getComments())
                        ))
                        .build()
        );

        notificationServiceInterface.createNotification(
                NotificationRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .employeeId(employee.getReferenceId())
                        .title("Separation Rejected")
                        .message("Your separation request has been rejected by your manager.")
                        .createdBy(managerId)
                        .build()
        );

        emailServiceInterface.sendSeparationRejectedEmail(
                employee.getEmail(),
                getFullName(employee),
                requestDTO.getComments()
        );

        return SeparationMapper.toResponse(updatedRequest, employee);
    }

    @Override
    public List<SeparationResponseDTO> getPendingHrSeparationRequests(
            UUID organizationId,
            UUID branchId
    ) {

        return separationRepository
                .findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNullOrderByCreatedAtDesc(
                        organizationId,
                        branchId,
                        SeparationRequest.SeparationStatus.MANAGER_APPROVED
                )
                .stream()
                .map(request -> {
                    Employee employee = getEmployee(
                            request.getEmployeeId(),
                            organizationId,
                            branchId
                    );
                    return SeparationMapper.toResponse(request, employee);
                })
                .toList();
    }

    @Override
    public SeparationResponseDTO hrApproveSeparation(
            UUID requestId,
            UUID organizationId,
            UUID branchId,
            SeparationReviewRequestDTO requestDTO
    ) {

        UUID hrUserId = currentUserServiceInterface.getCurrentUserId();
        UUID hrEmployeeId = currentUserServiceInterface.getCurrentEmployeeId();

        SeparationRequest request = getSeparationRequest(requestId, organizationId, branchId);

        if (request.getStatus() != SeparationRequest.SeparationStatus.MANAGER_APPROVED) {
            throw new InvalidRequestException("Only manager approved separation can be HR approved");
        }

        request.setStatus(SeparationRequest.SeparationStatus.HR_APPROVED);
        request.setApprovedLastWorkingDate(
                requestDTO.getApprovedLastWorkingDate() != null
                        ? requestDTO.getApprovedLastWorkingDate()
                        : request.getApprovedLastWorkingDate()
        );
        request.setHrId(hrEmployeeId);
        request.setHrComments(requestDTO.getComments());
        request.setHrReviewedAt(LocalDateTime.now());
        request.setModifiedBy(hrUserId);

        SeparationRequest updatedRequest = separationRepository.save(request);

        Employee employee = getEmployee(updatedRequest.getEmployeeId(), organizationId, branchId);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .performerId(hrUserId)
                        .actionType("HR_APPROVE")
                        .tableName("separation_request")
                        .recordId(updatedRequest.getReferenceId())
                        .oldValues(Map.of("status", "MANAGER_APPROVED"))
                        .newValues(Map.of(
                                "status", updatedRequest.getStatus().name(),
                                "hrComments", safe(requestDTO.getComments())
                        ))
                        .build()
        );

        notificationServiceInterface.createNotification(
                NotificationRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .employeeId(employee.getReferenceId())
                        .title("Separation HR Approved")
                        .message("Your separation request has been approved by HR.")
                        .createdBy(hrUserId)
                        .build()
        );

        emailServiceInterface.sendSeparationHrApprovedEmail(
                employee.getEmail(),
                getFullName(employee),
                updatedRequest.getApprovedLastWorkingDate().toString()
        );

        return SeparationMapper.toResponse(updatedRequest, employee);
    }

    @Override
    public SeparationResponseDTO hrRejectSeparation(
            UUID requestId,
            UUID organizationId,
            UUID branchId,
            SeparationReviewRequestDTO requestDTO
    ) {

        UUID hrUserId = currentUserServiceInterface.getCurrentUserId();

        SeparationRequest request = getSeparationRequest(requestId, organizationId, branchId);

        if (request.getStatus() != SeparationRequest.SeparationStatus.MANAGER_APPROVED) {
            throw new InvalidRequestException("Only manager approved separation can be HR rejected");
        }

        request.setStatus(SeparationRequest.SeparationStatus.REJECTED);
        request.setHrId(
                currentUserServiceInterface.getCurrentEmployeeId()
        );
        request.setHrComments(requestDTO.getComments());
        request.setHrReviewedAt(LocalDateTime.now());
        request.setModifiedBy(hrUserId);

        SeparationRequest updatedRequest = separationRepository.save(request);

        Employee employee = getEmployee(updatedRequest.getEmployeeId(), organizationId, branchId);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .performerId(hrUserId)
                        .actionType("HR_REJECT")
                        .tableName("separation_request")
                        .recordId(updatedRequest.getReferenceId())
                        .oldValues(Map.of("status", "MANAGER_APPROVED"))
                        .newValues(Map.of(
                                "status", updatedRequest.getStatus().name(),
                                "hrComments", safe(requestDTO.getComments())
                        ))
                        .build()
        );

        notificationServiceInterface.createNotification(
                NotificationRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .employeeId(employee.getReferenceId())
                        .title("Separation Rejected")
                        .message("Your separation request has been rejected by HR.")
                        .createdBy(hrUserId)
                        .build()
        );

        emailServiceInterface.sendSeparationRejectedEmail(
                employee.getEmail(),
                getFullName(employee),
                requestDTO.getComments()
        );

        return SeparationMapper.toResponse(updatedRequest, employee);
    }

    @Override
    public SeparationResponseDTO updateClearance(
            UUID requestId,
            UUID organizationId,
            UUID branchId,
            SeparationClearanceRequestDTO requestDTO
    ) {

        UUID hrUserId = currentUserServiceInterface.getCurrentUserId();

        SeparationRequest request = getSeparationRequest(requestId, organizationId, branchId);

        if (request.getStatus() ==
                SeparationRequest.SeparationStatus.EXIT_COMPLETED) {

            throw new InvalidRequestException(
                    "Exit process already completed"
            );
        }

        if (request.getStatus() != SeparationRequest.SeparationStatus.HR_APPROVED) {
            throw new InvalidRequestException("Clearance can be updated only after HR approval");
        }

        request.setAssetClearanceCompleted(requestDTO.getAssetClearanceCompleted());
        request.setFinalSettlementCompleted(requestDTO.getFinalSettlementCompleted());
        request.setExitInterviewCompleted(requestDTO.getExitInterviewCompleted());
        request.setModifiedBy(hrUserId);

        SeparationRequest updatedRequest = separationRepository.save(request);

        Employee employee = getEmployee(updatedRequest.getEmployeeId(), organizationId, branchId);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .performerId(hrUserId)
                        .actionType("UPDATE_CLEARANCE")
                        .tableName("separation_request")
                        .recordId(updatedRequest.getReferenceId())
                        .oldValues(Map.of())
                        .newValues(Map.of(
                                "assetClearanceCompleted", updatedRequest.getAssetClearanceCompleted(),
                                "finalSettlementCompleted", updatedRequest.getFinalSettlementCompleted(),
                                "exitInterviewCompleted", updatedRequest.getExitInterviewCompleted()
                        ))
                        .build()
        );

        return SeparationMapper.toResponse(updatedRequest, employee);
    }

    @Override
    public SeparationResponseDTO completeExit(
            UUID requestId,
            UUID organizationId,
            UUID branchId
    ) {

        UUID hrUserId = currentUserServiceInterface.getCurrentUserId();

        SeparationRequest request = getSeparationRequest(requestId, organizationId, branchId);

        if (request.getStatus() != SeparationRequest.SeparationStatus.HR_APPROVED) {
            throw new InvalidRequestException("Only HR approved separation can be completed");
        }

        if (LocalDate.now().isBefore(
                request.getApprovedLastWorkingDate()
        )) {

            throw new InvalidRequestException(
                    "Exit can only be completed on or after approved last working date"
            );
        }

        if (!Boolean.TRUE.equals(request.getAssetClearanceCompleted())
                || !Boolean.TRUE.equals(request.getFinalSettlementCompleted())
                || !Boolean.TRUE.equals(request.getExitInterviewCompleted())) {
            throw new InvalidRequestException("All clearances must be completed before exit completion");
        }


        List<AssetAssignment> activeAssets =
                assetAssignmentRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                                request.getEmployeeId(),
                                organizationId,
                                branchId
                        )
                        .stream()
                        .filter(asset ->
                                asset.getStatus() == Asset.AssetStatus.ASSIGNED
                        )
                        .toList();

        if (!activeAssets.isEmpty()) {

            throw new InvalidRequestException(
                    "Employee still has assigned company assets"
            );
        }

        request.setStatus(SeparationRequest.SeparationStatus.EXIT_COMPLETED);
        request.setModifiedBy(hrUserId);

        SeparationRequest updatedRequest = separationRepository.save(request);

        Employee employee = getEmployee(updatedRequest.getEmployeeId(), organizationId, branchId);
        employee.setStatus(Employee.EmployeeStatus.INACTIVE);
        employee.setEffectiveEndDate(updatedRequest.getApprovedLastWorkingDate());
        employee.setModifiedBy(hrUserId);
        employeeRepository.save(employee);

        appUserRepository
                .findByEmployeeIdAndDeletedAtIsNull(
                        employee.getReferenceId()
                )
                .ifPresent(appUser -> {

                    appUser.setActive(false);
                    appUser.setModifiedBy(hrUserId);

                    appUserRepository.save(appUser);
                });

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .performerId(hrUserId)
                        .actionType("EXIT_COMPLETED")
                        .tableName("separation_request")
                        .recordId(updatedRequest.getReferenceId())
                        .oldValues(Map.of("status", "HR_APPROVED"))
                        .newValues(Map.of("status", "EXIT_COMPLETED"))
                        .build()
        );

        notificationServiceInterface.createNotification(
                NotificationRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .employeeId(employee.getReferenceId())
                        .title("Exit Completed")
                        .message("Your exit process has been completed.")
                        .createdBy(hrUserId)
                        .build()
        );

        emailServiceInterface.sendExitCompletedEmail(
                employee.getEmail(),
                getFullName(employee),
                updatedRequest.getApprovedLastWorkingDate().toString()
        );

        return SeparationMapper.toResponse(updatedRequest, employee);
    }

    private void validateCreateRequest(SeparationRequestDTO requestDTO) {

        if (requestDTO.getSeparationType() == null) {
            throw new InvalidRequestException("Separation type is required");
        }

        if (requestDTO.getResignationDate() == null) {
            throw new InvalidRequestException("Resignation date is required");
        }

        if (requestDTO.getRequestedLastWorkingDate() == null) {
            throw new InvalidRequestException("Requested last working date is required");
        }

        if (requestDTO.getRequestedLastWorkingDate().isBefore(requestDTO.getResignationDate())) {
            throw new InvalidRequestException("Requested last working date cannot be before resignation date");
        }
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

    private SeparationRequest getSeparationRequest(
            UUID requestId,
            UUID organizationId,
            UUID branchId
    ) {

        return separationRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        requestId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Separation request not found"));
    }

    private String getFullName(Employee employee) {
        return employee.getLastName() == null
                ? employee.getFirstName()
                : employee.getFirstName() + " " + employee.getLastName();
    }

    private Object safe(Object value) {
        return value != null ? value : "";
    }


    @Override
    public SeparationDashboardResponseDTO getDashboard(
            UUID organizationId,
            UUID branchId
    ) {

        return SeparationDashboardResponseDTO.builder()

                .totalRequests(
                        separationRepository
                                .countByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                        organizationId,
                                        branchId
                                )
                )

                .requestedCount(
                        separationRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        SeparationRequest.SeparationStatus.REQUESTED
                                )
                )

                .managerApprovedCount(
                        separationRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        SeparationRequest.SeparationStatus.MANAGER_APPROVED
                                )
                )

                .hrApprovedCount(
                        separationRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        SeparationRequest.SeparationStatus.HR_APPROVED
                                )
                )

                .rejectedCount(
                        separationRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        SeparationRequest.SeparationStatus.REJECTED
                                )
                )

                .exitCompletedCount(
                        separationRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        SeparationRequest.SeparationStatus.EXIT_COMPLETED
                                )
                )

                .build();
    }
}
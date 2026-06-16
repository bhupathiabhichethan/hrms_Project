package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.ProfileUpdateResponseDTO;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.ProfileUpdateRequest;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.ProfileUpdateMapper;
import com.hrms.hrms_backend.repository.AppUserRepository;
import com.hrms.hrms_backend.repository.EmployeeRepository;
import com.hrms.hrms_backend.repository.ProfileUpdateRequestRepository;
import com.hrms.hrms_backend.service.interfaces.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileUpdateServiceImplementation implements ProfileUpdateServiceInterface {

    private final ProfileUpdateRequestRepository profileUpdateRequestRepository;
    private final EmployeeRepository employeeRepository;
    private final CurrentUserServiceInterface currentUserServiceInterface;
    private final NotificationServiceInterface notificationServiceInterface;
    private final AuditLogServiceInterface auditLogServiceInterface;
    private final EmailServiceInterface emailServiceInterface;

    private final AppUserRepository appUserRepository;

    @Override
    public ProfileUpdateResponseDTO createMyProfileUpdateRequest(ProfileUpdateRequestDTO requestDTO) {

        UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();
        UUID userId = currentUserServiceInterface.getCurrentUserId();

        if (requestDTO.getRequestedChanges() == null || requestDTO.getRequestedChanges().isEmpty()) {
            throw new InvalidRequestException("Requested changes are required");
        }

        Employee employee = getEmployee(employeeId, organizationId, branchId);
        if (employee.getStatus() != Employee.EmployeeStatus.ACTIVE) {

            throw new InvalidRequestException(
                    "Inactive employee cannot create profile update requests"
            );
        }
        boolean pendingRequestExists =
                profileUpdateRequestRepository
                        .existsByEmployeeIdAndOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId,
                                ProfileUpdateRequest.ApprovalStatus.PENDING
                        );

        if (pendingRequestExists) {

            throw new InvalidRequestException(
                    "You already have a pending profile update request"
            );
        }
        if(requestDTO.getRequestedChanges().size() > 10){

            throw new InvalidRequestException(
                    "Maximum 10 profile fields can be updated at once"
            );
        }

        ProfileUpdateRequest request = ProfileUpdateRequest.builder()
                .organizationId(organizationId)
                .branchId(branchId)
                .employeeId(employeeId)
                .requestedChanges(requestDTO.getRequestedChanges())
                .status(ProfileUpdateRequest.ApprovalStatus.PENDING)
                .createdBy(userId)
                .build();


        for (String field : requestDTO.getRequestedChanges().keySet()) {

            if (!Set.of(
                    "phone",
                    "address",
                    "emergencyPhone",
                    "bankName",
                    "accountHolderName",
                    "bankAccountNumber",
                    "bankIfscCode"
            ).contains(field)) {

                throw new InvalidRequestException(
                        "Profile update field not allowed: " + field
                );
            }
        }
        ProfileUpdateRequest savedRequest = profileUpdateRequestRepository.save(request);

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
                                .sendProfileUpdateRequestSubmittedEmail(
                                        hr.getEmail(),
                                        employeeName
                                )
                );

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .performerId(userId)
                        .actionType("CREATE")
                        .tableName("profile_update_request")
                        .recordId(savedRequest.getReferenceId())
                        .oldValues(Map.of())
                        .newValues(Map.of(
                                "employeeId", employeeId.toString(),
                                "status", savedRequest.getStatus().name(),
                                "requestedChanges", savedRequest.getRequestedChanges()
                        ))
                        .build()
        );

        return ProfileUpdateMapper.toResponse(savedRequest, employee);
    }

    @Override
    public List<ProfileUpdateResponseDTO> getMyProfileUpdateRequests() {

        UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        Employee employee = getEmployee(employeeId, organizationId, branchId);

        return profileUpdateRequestRepository
                .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(request -> ProfileUpdateMapper.toResponse(request, employee))
                .toList();
    }

    @Override
    public List<ProfileUpdateResponseDTO>
    getPendingProfileUpdateRequests() {

        UUID organizationId =
                currentUserServiceInterface
                        .getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface
                        .getCurrentBranchId();

        return profileUpdateRequestRepository
                .findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNullOrderByCreatedAtDesc(
                        organizationId,
                        branchId,
                        ProfileUpdateRequest.ApprovalStatus.PENDING
                )
                .stream()
                .map(request -> {

                    Employee employee = getEmployee(
                            request.getEmployeeId(),
                            organizationId,
                            branchId
                    );

                    return ProfileUpdateMapper.toResponse(
                            request,
                            employee
                    );
                })
                .toList();
    }

    @Override
    public ProfileUpdateResponseDTO approveProfileUpdateRequest(
            UUID requestId,
            ProfileUpdateReviewRequestDTO requestDTO
    ) {

        UUID organizationId =
                currentUserServiceInterface
                        .getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface
                        .getCurrentBranchId();

        UUID reviewerUserId =
                currentUserServiceInterface
                        .getCurrentUserId();

        ProfileUpdateRequest request =
                getProfileUpdateRequest(
                        requestId,
                        organizationId,
                        branchId
                );

        if (request.getStatus()
                != ProfileUpdateRequest.ApprovalStatus.PENDING) {

            throw new InvalidRequestException(
                    "Only pending profile update request can be approved"
            );
        }

        Employee employee = getEmployee(
                request.getEmployeeId(),
                organizationId,
                branchId
        );

        Map<String, Object> oldValues = Map.of(
                "phone", employee.getPhone() != null
                        ? employee.getPhone()
                        : "",

                "address", employee.getAddress() != null
                        ? employee.getAddress()
                        : "",

                "emergencyPhone",
                employee.getEmergencyPhone() != null
                        ? employee.getEmergencyPhone()
                        : "",

                "bankName", employee.getBankName() != null
                        ? employee.getBankName()
                        : "",

                "accountHolderName",
                employee.getAccountHolderName() != null
                        ? employee.getAccountHolderName()
                        : "",
                "bankAccountNumber",
                employee.getBankAccountNumber() != null
                        ? employee.getBankAccountNumber()
                        : "",

                "bankIfscCode",
                employee.getBankIfscCode() != null
                        ? employee.getBankIfscCode()
                        : ""


        );

        applyRequestedChanges(
                employee,
                request.getRequestedChanges()
        );

        employee.setModifiedBy(reviewerUserId);

        Employee updatedEmployee =
                employeeRepository.save(employee);

        request.setStatus(
                ProfileUpdateRequest.ApprovalStatus.APPROVED
        );

        request.setReviewedBy(reviewerUserId);

        request.setReviewerComments(
                requestDTO.getReviewerComments()
        );

        request.setModifiedBy(reviewerUserId);

        ProfileUpdateRequest updatedRequest =
                profileUpdateRequestRepository.save(request);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .performerId(reviewerUserId)
                        .actionType("APPROVE")
                        .tableName("profile_update_request")
                        .recordId(updatedRequest.getReferenceId())
                        .oldValues(Map.of(
                                "status", "PENDING"
                        ))
                        .newValues(Map.of(
                                "status", "APPROVED",
                                "reviewerComments",
                                requestDTO.getReviewerComments() != null
                                        ? requestDTO.getReviewerComments()
                                        : ""
                        ))
                        .build()
        );

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .performerId(reviewerUserId)
                        .actionType("UPDATE")
                        .tableName("employee")
                        .recordId(updatedEmployee.getReferenceId())
                        .oldValues(oldValues)
                        .newValues(request.getRequestedChanges())
                        .build()
        );

        notificationServiceInterface.createNotification(
                NotificationRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .employeeId(employee.getReferenceId())
                        .title("Profile Update Approved")
                        .message(
                                "Your profile update request has been approved."
                        )
                        .createdBy(reviewerUserId)
                        .build()
        );

        String employeeName =
                employee.getFirstName()
                        + (
                        employee.getLastName() != null
                                ? " " + employee.getLastName()
                                : ""
                );

        emailServiceInterface
                .sendProfileUpdateApprovedEmail(
                        employee.getEmail(),
                        employeeName
                );

        return ProfileUpdateMapper.toResponse(
                updatedRequest,
                updatedEmployee
        );
    }

    @Override
    public ProfileUpdateResponseDTO rejectProfileUpdateRequest(
            UUID requestId,
            ProfileUpdateReviewRequestDTO requestDTO
    ) {

        UUID organizationId =
                currentUserServiceInterface
                        .getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface
                        .getCurrentBranchId();

        UUID reviewerUserId =
                currentUserServiceInterface
                        .getCurrentUserId();

        ProfileUpdateRequest request =
                getProfileUpdateRequest(
                        requestId,
                        organizationId,
                        branchId
                );

        if (request.getStatus()
                != ProfileUpdateRequest.ApprovalStatus.PENDING) {

            throw new InvalidRequestException(
                    "Only pending profile update request can be rejected"
            );
        }

        Employee employee = getEmployee(
                request.getEmployeeId(),
                organizationId,
                branchId
        );

        request.setStatus(
                ProfileUpdateRequest.ApprovalStatus.REJECTED
        );

        request.setReviewedBy(reviewerUserId);

        request.setReviewerComments(
                requestDTO.getReviewerComments()
        );

        request.setModifiedBy(reviewerUserId);

        ProfileUpdateRequest updatedRequest =
                profileUpdateRequestRepository.save(request);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .performerId(reviewerUserId)
                        .actionType("REJECT")
                        .tableName("profile_update_request")
                        .recordId(updatedRequest.getReferenceId())
                        .oldValues(Map.of(
                                "status", "PENDING"
                        ))
                        .newValues(Map.of(
                                "status", "REJECTED",
                                "reviewerComments",
                                requestDTO.getReviewerComments() != null
                                        ? requestDTO.getReviewerComments()
                                        : ""
                        ))
                        .build()
        );

        notificationServiceInterface.createNotification(
                NotificationRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .employeeId(employee.getReferenceId())
                        .title("Profile Update Rejected")
                        .message(
                                "Your profile update request has been rejected."
                        )
                        .createdBy(reviewerUserId)
                        .build()
        );

        String employeeName =
                employee.getFirstName()
                        + (
                        employee.getLastName() != null
                                ? " " + employee.getLastName()
                                : ""
                );

        emailServiceInterface
                .sendProfileUpdateRejectedEmail(
                        employee.getEmail(),
                        employeeName,
                        requestDTO.getReviewerComments()
                );

        return ProfileUpdateMapper.toResponse(
                updatedRequest,
                employee
        );
    }

    private void applyRequestedChanges(
            Employee employee,
            Map<String, Object> changes
    ) {

        for (Map.Entry<String, Object> entry : changes.entrySet()) {

            String field = entry.getKey();
            Object value = entry.getValue();

            switch (field) {

                case "phone" -> employee.setPhone(value != null ? value.toString() : null);

                case "address" -> employee.setAddress(value != null ? value.toString() : null);

                case "emergencyPhone" -> employee.setEmergencyPhone(value != null ? value.toString() : null);

                case "bankName" -> employee.setBankName(value != null ? value.toString() : null);

                case "accountHolderName" -> employee.setAccountHolderName(value != null ? value.toString() : null);


                case "bankAccountNumber" ->
                        employee.setBankAccountNumber(
                                value != null ? value.toString() : null
                        );

                case "bankIfscCode" ->
                        employee.setBankIfscCode(
                                value != null ? value.toString() : null
                        );

                default -> throw new InvalidRequestException(
                        "Profile update field not allowed: " + field
                );
            }
        }
    }

    private Employee getEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        return employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
    }

    private ProfileUpdateRequest getProfileUpdateRequest(
            UUID requestId,
            UUID organizationId,
            UUID branchId
    ) {

        return profileUpdateRequestRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        requestId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Profile update request not found"));
    }
}
package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.AuditLogRequestDTO;
import com.hrms.hrms_backend.dto.request.EmergencyContactRequestDTO;
import com.hrms.hrms_backend.dto.response.EmergencyContactResponseDTO;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.EmergencyContact;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.EmergencyContactMapper;
import com.hrms.hrms_backend.repository.EmployeeRepository;
import com.hrms.hrms_backend.repository.EmergencyContactRepository;
import com.hrms.hrms_backend.service.interfaces.AuditLogServiceInterface;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;
import com.hrms.hrms_backend.service.interfaces.EmergencyContactServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmergencyContactServiceImplementation implements EmergencyContactServiceInterface {

    private final EmergencyContactRepository emergencyContactRepository;
    private final EmployeeRepository employeeRepository;
    private final AuditLogServiceInterface auditLogServiceInterface;
    private final CurrentUserServiceInterface currentUserServiceInterface;
    @Override
    public EmergencyContactResponseDTO createContact(EmergencyContactRequestDTO requestDTO) {

        validateRequest(requestDTO);

        Employee employee = getEmployee(
                requestDTO.getEmployeeId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId()
        );

        List<EmergencyContact> existingContacts =
                emergencyContactRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                requestDTO.getEmployeeId(),
                                requestDTO.getOrganizationId(),
                                requestDTO.getBranchId()
                        );

        boolean phoneAlreadyExists =
                existingContacts.stream()
                        .anyMatch(contact ->
                                contact.getPhoneNumber()
                                        .equals(requestDTO.getPhoneNumber())
                        );

        if (phoneAlreadyExists) {

            throw new InvalidRequestException(
                    "Emergency contact phone number already exists"
            );
        }

        if (Boolean.TRUE.equals(requestDTO.getIsPrimary())) {
            removeExistingPrimary(
                    requestDTO.getEmployeeId(),
                    requestDTO.getOrganizationId(),
                    requestDTO.getBranchId(),
                    currentUserServiceInterface.getCurrentUserId()
            );
        }

        EmergencyContact contact = EmergencyContactMapper.toEntity(requestDTO);
        contact.setCreatedBy(
                currentUserServiceInterface.getCurrentUserId()
        );
        EmergencyContact savedContact = emergencyContactRepository.save(contact);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(savedContact.getOrganizationId())
                        .branchId(savedContact.getBranchId())
                        .performerId(
                                currentUserServiceInterface.getCurrentUserId()
                        )
                        .actionType("CREATE")
                        .tableName("emergency_contact")
                        .recordId(savedContact.getReferenceId())
                        .oldValues(Map.of())
                        .newValues(Map.of(
                                "employeeId", savedContact.getEmployeeId().toString(),
                                "contactName", savedContact.getContactName(),
                                "relationship", safe(savedContact.getRelationship()),
                                "phoneNumber", savedContact.getPhoneNumber(),
                                "isPrimary", savedContact.getIsPrimary()
                        ))
                        .build()
        );

        return EmergencyContactMapper.toResponse(savedContact, employee);
    }

    @Override
    public List<EmergencyContactResponseDTO> getEmployeeContacts(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        Employee employee = getEmployee(employeeId, organizationId, branchId);

        return emergencyContactRepository
                .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(contact -> EmergencyContactMapper.toResponse(contact, employee))
                .toList();
    }
    @Override
    public EmergencyContactResponseDTO updateContact(
            UUID contactId,
            EmergencyContactRequestDTO requestDTO
    ) {

        validateRequest(requestDTO);

        EmergencyContact contact = emergencyContactRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        contactId,
                        requestDTO.getOrganizationId(),
                        requestDTO.getBranchId()
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Emergency contact not found"
                        )
                );

        Employee employee = getEmployee(
                requestDTO.getEmployeeId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId()
        );

        // Duplicate phone validation
        List<EmergencyContact> existingContacts =
                emergencyContactRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                requestDTO.getEmployeeId(),
                                requestDTO.getOrganizationId(),
                                requestDTO.getBranchId()
                        );

        boolean duplicatePhone =
                existingContacts.stream()
                        .anyMatch(existing ->
                                !existing.getReferenceId().equals(contactId)
                                        && existing.getPhoneNumber()
                                        .equals(requestDTO.getPhoneNumber())
                        );

        if (duplicatePhone) {
            throw new InvalidRequestException(
                    "Emergency contact phone number already exists"
            );
        }

        Map<String, Object> oldValues = Map.of(
                "contactName", safe(contact.getContactName()),
                "relationship", safe(contact.getRelationship()),
                "phoneNumber", safe(contact.getPhoneNumber()),
                "alternatePhone", safe(contact.getAlternatePhone()),
                "address", safe(contact.getAddress()),
                "isPrimary", contact.getIsPrimary() != null
                        ? contact.getIsPrimary()
                        : false
        );

        if (Boolean.TRUE.equals(requestDTO.getIsPrimary())) {

            removeExistingPrimary(
                    requestDTO.getEmployeeId(),
                    requestDTO.getOrganizationId(),
                    requestDTO.getBranchId(),
                    currentUserServiceInterface.getCurrentUserId()
            );
        }

        contact.setEmployeeId(requestDTO.getEmployeeId());
        contact.setContactName(requestDTO.getContactName());
        contact.setRelationship(requestDTO.getRelationship());
        contact.setPhoneNumber(requestDTO.getPhoneNumber());
        contact.setAlternatePhone(requestDTO.getAlternatePhone());
        contact.setAddress(requestDTO.getAddress());
        contact.setIsPrimary(requestDTO.getIsPrimary());
        contact.setModifiedAt(LocalDateTime.now());
        contact.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        EmergencyContact updatedContact =
                emergencyContactRepository.save(contact);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(updatedContact.getOrganizationId())
                        .branchId(updatedContact.getBranchId())
                        .performerId(
                                currentUserServiceInterface.getCurrentUserId()
                        )
                        .actionType("UPDATE")
                        .tableName("emergency_contact")
                        .recordId(updatedContact.getReferenceId())
                        .oldValues(oldValues)
                        .newValues(Map.of(
                                "contactName", updatedContact.getContactName(),
                                "relationship", safe(updatedContact.getRelationship()),
                                "phoneNumber", updatedContact.getPhoneNumber(),
                                "alternatePhone", safe(updatedContact.getAlternatePhone()),
                                "address", safe(updatedContact.getAddress()),
                                "isPrimary", updatedContact.getIsPrimary() != null
                                        ? updatedContact.getIsPrimary()
                                        : false
                        ))
                        .build()
        );

        return EmergencyContactMapper.toResponse(
                updatedContact,
                employee
        );
    }
    @Override
    public EmergencyContactResponseDTO deleteContact(
            UUID contactId,
            UUID organizationId,
            UUID branchId,
            UUID deletedBy
    ) {

        EmergencyContact contact = emergencyContactRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        contactId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Emergency contact not found"));

        Employee employee = getEmployee(
                contact.getEmployeeId(),
                organizationId,
                branchId
        );

        contact.setDeletedAt(LocalDateTime.now());
        contact.setModifiedAt(LocalDateTime.now());
        contact.setModifiedBy(deletedBy);

        EmergencyContact deletedContact = emergencyContactRepository.save(contact);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(deletedContact.getOrganizationId())
                        .branchId(deletedContact.getBranchId())
                        .performerId(deletedBy)
                        .actionType("DELETE")
                        .tableName("emergency_contact")
                        .recordId(deletedContact.getReferenceId())
                        .oldValues(Map.of(
                                "contactName", safe(deletedContact.getContactName()),
                                "phoneNumber", safe(deletedContact.getPhoneNumber()),
                                "isPrimary", deletedContact.getIsPrimary() != null
                                        ? deletedContact.getIsPrimary()
                                        : false
                        ))
                        .newValues(Map.of(
                                "deletedAt", deletedContact.getDeletedAt().toString()
                        ))
                        .build()
        );

        return EmergencyContactMapper.toResponse(deletedContact, employee);
    }

    private void removeExistingPrimary(
            UUID employeeId,
            UUID organizationId,
            UUID branchId,
            UUID modifiedBy
    ) {

        List<EmergencyContact> primaryContacts =
                emergencyContactRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndIsPrimaryTrueAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        );

        for (EmergencyContact primary : primaryContacts) {
            primary.setIsPrimary(false);
            primary.setModifiedAt(LocalDateTime.now());
            primary.setModifiedBy(modifiedBy);
            emergencyContactRepository.save(primary);
        }
    }

    private void validateRequest(EmergencyContactRequestDTO requestDTO) {

        if (requestDTO.getOrganizationId() == null) {
            throw new InvalidRequestException("Organization id is required");
        }

        if (requestDTO.getBranchId() == null) {
            throw new InvalidRequestException("Branch id is required");
        }

        if (requestDTO.getEmployeeId() == null) {
            throw new InvalidRequestException("Employee id is required");
        }

        if (requestDTO.getContactName() == null || requestDTO.getContactName().isBlank()) {
            throw new InvalidRequestException("Emergency contact name is required");
        }

        if (requestDTO.getPhoneNumber() == null || requestDTO.getPhoneNumber().isBlank()) {
            throw new InvalidRequestException("Emergency contact phone is required");
        }

        if (requestDTO.getRelationship() == null
                || requestDTO.getRelationship().isBlank()) {

            throw new InvalidRequestException(
                    "Relationship is required"
            );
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

    private Object safe(Object value) {
        return value != null ? value : "";
    }
}
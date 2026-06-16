package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.EmergencyContactRequestDTO;
import com.hrms.hrms_backend.dto.response.EmergencyContactResponseDTO;
import com.hrms.hrms_backend.entity.EmergencyContact;

import java.util.List;
import java.util.UUID;

public interface EmergencyContactServiceInterface {

    EmergencyContactResponseDTO createContact(EmergencyContactRequestDTO requestDTO);

    List<EmergencyContactResponseDTO> getEmployeeContacts(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    EmergencyContactResponseDTO updateContact(
            UUID contactId,
            EmergencyContactRequestDTO requestDTO
    );

    EmergencyContactResponseDTO deleteContact(
            UUID contactId,
            UUID organizationId,
            UUID branchId,
            UUID deletedBy
    );
//
//    List<EmergencyContact>
//    findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
//            UUID employeeId,
//            UUID organizationId,
//            UUID branchId
//    );
}
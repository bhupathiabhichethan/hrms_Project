package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.EmergencyContactRequestDTO;
import com.hrms.hrms_backend.dto.response.EmergencyContactResponseDTO;
import com.hrms.hrms_backend.service.interfaces.EmergencyContactServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/emergency-contacts")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('HR','ADMIN')")
public class EmergencyContactController {

    private final EmergencyContactServiceInterface emergencyContactServiceInterface;

    @PostMapping
    public EmergencyContactResponseDTO createContact(
            @RequestBody EmergencyContactRequestDTO requestDTO
    ) {
        return emergencyContactServiceInterface.createContact(requestDTO);
    }

    @GetMapping("/employee/{employeeId}")
    public List<EmergencyContactResponseDTO> getEmployeeContacts(
            @PathVariable UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return emergencyContactServiceInterface.getEmployeeContacts(
                employeeId,
                organizationId,
                branchId
        );
    }

    @PutMapping("/{contactId}")
    public EmergencyContactResponseDTO updateContact(
            @PathVariable UUID contactId,
            @RequestBody EmergencyContactRequestDTO requestDTO
    ) {
        return emergencyContactServiceInterface.updateContact(contactId, requestDTO);
    }

    @DeleteMapping("/{contactId}")
    public EmergencyContactResponseDTO deleteContact(
            @PathVariable UUID contactId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestParam UUID deletedBy
    ) {
        return emergencyContactServiceInterface.deleteContact(
                contactId,
                organizationId,
                branchId,
                deletedBy
        );
    }
}
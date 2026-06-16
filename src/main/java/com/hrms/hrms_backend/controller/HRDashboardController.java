package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.response.EmployeeDocumentResponseDTO;
import com.hrms.hrms_backend.dto.response.HRDashboardResponseDTO;
import com.hrms.hrms_backend.service.interfaces.EmployeeDocumentServiceInterface;
import com.hrms.hrms_backend.service.interfaces.HRDashboardServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/hr/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('HR','ADMIN')")
public class HRDashboardController {

    private final HRDashboardServiceInterface hrDashboardServiceInterface;
    private final EmployeeDocumentServiceInterface employeeDocumentServiceInterface;

    @GetMapping
    public HRDashboardResponseDTO getDashboard(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {

        return hrDashboardServiceInterface.getDashboard(date);
    }

    @GetMapping("/pending-document-verifications")
    public List<EmployeeDocumentResponseDTO>
    getPendingDocumentVerifications() {

        return employeeDocumentServiceInterface
                .getPendingDocumentVerifications();
    }
}
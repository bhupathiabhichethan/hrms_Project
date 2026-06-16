package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.response.AdminDashboardResponseDTO;
import com.hrms.hrms_backend.service.interfaces.AdminDashboardServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final AdminDashboardServiceInterface
            adminDashboardServiceInterface;

    @GetMapping
    public AdminDashboardResponseDTO getAdminDashboard() {

        return adminDashboardServiceInterface
                .getAdminDashboard();
    }
}
package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.response.HRDashboardResponseDTO;

import java.time.LocalDate;
import java.util.UUID;

public interface HRDashboardServiceInterface {

    HRDashboardResponseDTO getDashboard(LocalDate date);
}
package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.PayrollProcessRequestDTO;
import com.hrms.hrms_backend.dto.response.PayrollCalculationResponseDTO;

public interface PayrollCalculationServiceInterface {

    PayrollCalculationResponseDTO calculatePayroll(
            PayrollProcessRequestDTO requestDTO
    );
}
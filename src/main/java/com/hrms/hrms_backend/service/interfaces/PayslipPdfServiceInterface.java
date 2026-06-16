package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.response.PayslipResponseDTO;
import com.hrms.hrms_backend.dto.request.BulkPayslipGenerateRequestDTO;

import java.util.List;

import java.util.UUID;

public interface PayslipPdfServiceInterface {

    PayslipResponseDTO generatePayslipPdf(UUID payrollId);

    List<PayslipResponseDTO> generateBulkPayslips(
            BulkPayslipGenerateRequestDTO requestDTO
    );
}
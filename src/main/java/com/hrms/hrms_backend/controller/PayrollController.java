package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.service.interfaces.PayrollServiceInterface;
import com.hrms.hrms_backend.service.interfaces.PayslipPdfServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('HR','ADMIN')")
public class PayrollController {

    private final PayrollServiceInterface payrollServiceInterface;
    private final PayslipPdfServiceInterface payslipPdfServiceInterface;

    @PostMapping("/components")
    public List<SalaryComponentResponseDTO> createSalaryComponents(
            @RequestBody List<SalaryComponentRequestDTO> requestDTOs
    ) {
        return payrollServiceInterface.createSalaryComponents(requestDTOs);
    }

    @GetMapping("/components")
    public List<SalaryComponentResponseDTO> getSalaryComponents(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return payrollServiceInterface.getSalaryComponents(
                organizationId,
                branchId
        );
    }

    @PostMapping("/salary-structures")
    public List<EmployeeSalaryStructureResponseDTO> assignSalaryStructures(
            @RequestBody List<EmployeeSalaryStructureRequestDTO> requestDTOs
    ) {
        return payrollServiceInterface.assignSalaryStructures(requestDTOs);
    }

    @PostMapping("/salary-structures/revise")
    public EmployeeSalaryStructureResponseDTO reviseSalaryStructure(
            @RequestBody SalaryStructureRevisionRequestDTO requestDTO
    ) {
        return payrollServiceInterface.reviseSalaryStructure(requestDTO);
    }

    @GetMapping("/salary-structures/employee/{employeeId}")
    public List<EmployeeSalaryStructureResponseDTO> getEmployeeSalaryStructure(
            @PathVariable UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return payrollServiceInterface.getEmployeeSalaryStructure(
                employeeId,
                organizationId,
                branchId
        );
    }

    @PostMapping("/pay-cycles")
    public List<PayCycleResponseDTO> createPayCycles(
            @RequestBody List<PayCycleRequestDTO> requestDTOs
    ) {
        return payrollServiceInterface.createPayCycles(requestDTOs);
    }

    @GetMapping("/pay-cycles")
    public List<PayCycleResponseDTO> getPayCycles(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return payrollServiceInterface.getPayCycles(
                organizationId,
                branchId
        );
    }

    @PostMapping("/process")
    public PayrollResponseDTO processPayroll(
            @RequestBody PayrollProcessRequestDTO requestDTO
    ) {
        return payrollServiceInterface.processPayroll(requestDTO);
    }

    @PutMapping("/{payrollId}/mark-paid")
    public PayrollResponseDTO markPayrollAsPaid(
            @PathVariable UUID payrollId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody PayrollPaymentRequestDTO requestDTO
    ) {
        return payrollServiceInterface.markPayrollAsPaid(
                payrollId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @GetMapping("/employee/{employeeId}")
    public List<PayrollResponseDTO> getPayrollsByEmployee(
            @PathVariable UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return payrollServiceInterface.getPayrollsByEmployee(
                employeeId,
                organizationId,
                branchId
        );
    }

    @GetMapping("/payslip/{payrollId}")
    public PayslipResponseDTO getPayslipByPayroll(
            @PathVariable UUID payrollId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return payrollServiceInterface.getPayslipByPayroll(
                payrollId,
                organizationId,
                branchId
        );
    }

    @GetMapping("/gl-postings/{payrollId}")
    public List<GlPostingResponseDTO> getGlPostingsByPayroll(
            @PathVariable UUID payrollId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return payrollServiceInterface.getGlPostingsByPayroll(
                payrollId,
                organizationId,
                branchId
        );
    }

    @PostMapping("/payslips/generate/{payrollId}")
    public PayslipResponseDTO generatePayslipPdf(@PathVariable UUID payrollId) {
        return payslipPdfServiceInterface.generatePayslipPdf(payrollId);
    }

    @PostMapping("/payslips/generate-bulk")
    public List<PayslipResponseDTO> generateBulkPayslips(
            @RequestBody BulkPayslipGenerateRequestDTO requestDTO
    ) {
        return payslipPdfServiceInterface.generateBulkPayslips(requestDTO);
    }



    @PutMapping("/{payrollId}/lock")
    public ResponseEntity<PayrollResponseDTO> lockPayroll(
            @PathVariable UUID payrollId,

            @RequestParam UUID organizationId,

            @RequestParam UUID branchId,

            @RequestBody PayrollLockRequestDTO requestDTO
    ) {

        return ResponseEntity.ok(
                payrollServiceInterface.lockPayroll(                        payrollId,
                        organizationId,
                        branchId,
                        requestDTO
                )
        );
    }


    @PutMapping("/{payrollId}/cancel")
    public ResponseEntity<PayrollResponseDTO> cancelPayroll(
            @PathVariable UUID payrollId,

            @RequestParam UUID organizationId,

            @RequestParam UUID branchId,

            @RequestBody PayrollCancelRequestDTO requestDTO
    ) {

        return ResponseEntity.ok(
                payrollServiceInterface.cancelPayroll(
                        payrollId,
                        organizationId,
                        branchId,
                        requestDTO
                )
        );
    }
}

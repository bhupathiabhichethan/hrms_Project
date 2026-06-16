package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;

import java.util.List;
import java.util.UUID;

public interface PayrollServiceInterface {

    List<SalaryComponentResponseDTO> createSalaryComponents(
            List<SalaryComponentRequestDTO> requestDTOs
    );

    List<SalaryComponentResponseDTO> getSalaryComponents(
            UUID organizationId,
            UUID branchId
    );

    List<EmployeeSalaryStructureResponseDTO> assignSalaryStructures(
            List<EmployeeSalaryStructureRequestDTO> requestDTOs
    );

    EmployeeSalaryStructureResponseDTO reviseSalaryStructure(
            SalaryStructureRevisionRequestDTO requestDTO
    );

    List<EmployeeSalaryStructureResponseDTO> getEmployeeSalaryStructure(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<PayCycleResponseDTO> createPayCycles(
            List<PayCycleRequestDTO> requestDTOs
    );

    List<PayCycleResponseDTO> getPayCycles(
            UUID organizationId,
            UUID branchId
    );

    PayrollResponseDTO processPayroll(
            PayrollProcessRequestDTO requestDTO
    );

    PayrollResponseDTO markPayrollAsPaid(
            UUID payrollId,
            UUID organizationId,
            UUID branchId,
            PayrollPaymentRequestDTO requestDTO
    );

    List<PayrollResponseDTO> getPayrollsByEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    PayslipResponseDTO getPayslipByPayroll(
            UUID payrollId,
            UUID organizationId,
            UUID branchId
    );

    List<GlPostingResponseDTO> getGlPostingsByPayroll(
            UUID payrollId,
            UUID organizationId,
            UUID branchId
    );


    PayrollResponseDTO lockPayroll(
            UUID payrollId,
            UUID organizationId,
            UUID branchId,
            PayrollLockRequestDTO requestDTO
    );

    PayrollResponseDTO cancelPayroll(
            UUID payrollId,
            UUID organizationId,
            UUID branchId,
            PayrollCancelRequestDTO requestDTO
    );
}
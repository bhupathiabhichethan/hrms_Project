package com.hrms.hrms_backend.mapper;

//import com.hrms.hrms_backend.dto.request.EmployeeSalaryStructureRequestDTO;
import com.hrms.hrms_backend.dto.request.PayCycleRequestDTO;
import com.hrms.hrms_backend.dto.request.SalaryComponentRequestDTO;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.entity.*;

import java.time.LocalDateTime;
import java.util.List;

public class PayrollMapper {

    private PayrollMapper() {
    }

    public static SalaryComponent toSalaryComponentEntity(
            SalaryComponentRequestDTO dto
    ) {

        return SalaryComponent.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .componentName(dto.getComponentName())
                .componentType(dto.getComponentType())
                .isTaxable(dto.getIsTaxable())
                .isStatutory(dto.getIsStatutory())
                .createdAt(LocalDateTime.now())
                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static SalaryComponentResponseDTO toSalaryComponentResponse(
            SalaryComponent component
    ) {

        return SalaryComponentResponseDTO.builder()
                .referenceId(component.getReferenceId())
                .organizationId(component.getOrganizationId())
                .branchId(component.getBranchId())
                .componentName(component.getComponentName())
                .componentType(component.getComponentType())
                .isTaxable(component.getIsTaxable())
                .isStatutory(component.getIsStatutory())
                .createdAt(component.getCreatedAt())
                .modifiedAt(component.getModifiedAt())
                .createdBy(component.getCreatedBy())
                .modifiedBy(component.getModifiedBy())
                .build();
    }

//    public static EmployeeSalaryStructure toEmployeeSalaryStructureEntity(
//            EmployeeSalaryStructureRequestDTO dto
//    ) {
//
//        return EmployeeSalaryStructure.builder()
//                .organizationId(dto.getOrganizationId())
//                .branchId(dto.getBranchId())
//                .employeeId(dto.getEmployeeId())
//                .componentId(dto.getComponentId())
//                .amount(dto.getAmount())
//                .effectiveFrom(dto.getEffectiveFrom())
//                .effectiveTo(dto.getEffectiveTo())
//                .createdAt(LocalDateTime.now())
//                .createdBy(dto.getCreatedBy())
//                .build();
//    }
public static EmployeeSalaryStructureResponseDTO
toEmployeeSalaryStructureResponse(
        EmployeeSalaryStructure structure,
        Employee employee,
        SalaryComponent component
) {

    return EmployeeSalaryStructureResponseDTO.builder()
            .referenceId(structure.getReferenceId())
            .organizationId(structure.getOrganizationId())
            .branchId(structure.getBranchId())
            .employeeId(structure.getEmployeeId())
            .employeeName(employee != null ? getFullName(employee) : null)
            .employeeCode(employee != null ? employee.getEmployeeCode() : null)
            .componentId(structure.getComponentId())
            .componentName(component != null ? component.getComponentName() : null)
            .componentType(
                    component != null
                            ? component.getComponentType().name()
                            : null
            )
            .amount(structure.getAmount())
            .effectiveFrom(structure.getEffectiveFrom())
            .effectiveTo(structure.getEffectiveTo())
            .createdAt(structure.getCreatedAt())
            .modifiedAt(structure.getModifiedAt())
            .createdBy(structure.getCreatedBy())
            .modifiedBy(structure.getModifiedBy())
            .build();
}
    public static PayCycle toPayCycleEntity(
            PayCycleRequestDTO dto
    ) {

        return PayCycle.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .cycleName(dto.getCycleName())
                .startDay(dto.getStartDay())
                .endDay(dto.getEndDay())
                .payDay(dto.getPayDay())
                .createdAt(LocalDateTime.now())
                .createdBy(dto.getCreatedBy())
                .build();
    }
    public static PayCycleResponseDTO toPayCycleResponse(
            PayCycle payCycle
    ) {

        return PayCycleResponseDTO.builder()
                .referenceId(payCycle.getReferenceId())
                .organizationId(payCycle.getOrganizationId())
                .branchId(payCycle.getBranchId())
                .cycleName(payCycle.getCycleName())
                .startDay(payCycle.getStartDay())
                .endDay(payCycle.getEndDay())
                .payDay(payCycle.getPayDay())
                .createdAt(payCycle.getCreatedAt())
                .modifiedAt(payCycle.getModifiedAt())
                .createdBy(payCycle.getCreatedBy())
                .modifiedBy(payCycle.getModifiedBy())
                .build();
    }

    public static PayrollResponseDTO toPayrollResponse(
            Payroll payroll,
            Employee employee,
            PayCycle payCycle,
            List<PayrollItem> payrollItems
    ) {

        return PayrollResponseDTO.builder()
                .referenceId(payroll.getReferenceId())
                .organizationId(payroll.getOrganizationId())
                .branchId(payroll.getBranchId())
                .employeeId(payroll.getEmployeeId())
                .employeeName(employee != null ? getFullName(employee) : null)
                .employeeCode(employee != null ? employee.getEmployeeCode() : null)
                .payCycleId(payroll.getPayCycleId())
                .payCycleName(
                        payCycle != null
                                ? payCycle.getCycleName()
                                : null
                )
                .payPeriodStart(payroll.getPayPeriodStart())
                .payPeriodEnd(payroll.getPayPeriodEnd())
                .grossSalary(payroll.getGrossSalary())
                .totalDeductions(payroll.getTotalDeductions())
                .netSalary(payroll.getNetSalary())
                .isOffCycle(payroll.getIsOffCycle())
                .offCycleReason(payroll.getOffCycleReason())
                .bankReferenceNo(payroll.getBankReferenceNo())
                .processedAt(payroll.getProcessedAt())
                .status(payroll.getStatus())
                .createdAt(payroll.getCreatedAt())
                .modifiedAt(payroll.getModifiedAt())
                .presentDays(payroll.getPresentDays())
                .absentDays(payroll.getAbsentDays())
                .paidLeaveDays(payroll.getPaidLeaveDays())
                .unpaidLeaveDays(payroll.getUnpaidLeaveDays())
                .payableDays(payroll.getPayableDays())
                .lopDays(payroll.getLopDays())

                .lopDeduction(payroll.getLopDeduction())
                .overtimeHours(payroll.getOvertimeHours())
                .overtimeAmount(payroll.getOvertimeAmount())
                .payrollItems(
                        payrollItems != null
                                ? payrollItems.stream()
                                .map(PayrollMapper::toPayrollItemResponse)
                                .toList()
                                : List.of()
                )
                .createdBy(payroll.getCreatedBy())
                .modifiedBy(payroll.getModifiedBy())
                .build();
    }
    public static PayslipResponseDTO toPayslipResponse(
            Payslip payslip
    ) {

        return PayslipResponseDTO.builder()
                .referenceId(payslip.getReferenceId())
                .organizationId(payslip.getOrganizationId())
                .branchId(payslip.getBranchId())
                .payrollId(payslip.getPayrollId())
                .filePath(payslip.getFilePath())
                .generatedAt(payslip.getGeneratedAt())
                .createdAt(payslip.getCreatedAt())
                .modifiedAt(payslip.getModifiedAt())
                .createdBy(payslip.getCreatedBy())
                .modifiedBy(payslip.getModifiedBy())
                .build();
    }

    public static PayrollItemResponseDTO toPayrollItemResponse(
            PayrollItem payrollItem
    ) {

        return PayrollItemResponseDTO.builder()
                .referenceId(payrollItem.getReferenceId())
                .payrollId(payrollItem.getPayrollId())
                .componentName(payrollItem.getComponentName())
                .itemType(payrollItem.getItemType())
                .amount(payrollItem.getAmount())
                .remarks(payrollItem.getRemarks())
                .createdBy(payrollItem.getCreatedBy())
                .modifiedBy(payrollItem.getModifiedBy())
                .build();
    }
    public static GlPostingResponseDTO toGlPostingResponse(
            GlPosting glPosting
    ) {

        return GlPostingResponseDTO.builder()
                .referenceId(glPosting.getReferenceId())
                .organizationId(glPosting.getOrganizationId())
                .branchId(glPosting.getBranchId())
                .payrollId(glPosting.getPayrollId())
                .postingDate(glPosting.getPostingDate())
                .accountCode(glPosting.getAccountCode())
                .debitAmount(glPosting.getDebitAmount())
                .creditAmount(glPosting.getCreditAmount())
                .remarks(glPosting.getRemarks())
                .createdAt(glPosting.getCreatedAt())
                .modifiedAt(glPosting.getModifiedAt())
                .createdBy(glPosting.getCreatedBy())
                .modifiedBy(glPosting.getModifiedBy())
                .build();
    }

    private static String getFullName(Employee employee) {

        return employee.getLastName() == null
                ? employee.getFirstName()
                : employee.getFirstName() + " " + employee.getLastName();
    }
}
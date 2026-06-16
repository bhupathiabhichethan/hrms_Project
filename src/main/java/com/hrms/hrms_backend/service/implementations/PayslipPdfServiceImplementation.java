package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.response.PayslipResponseDTO;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.Payroll;
import com.hrms.hrms_backend.entity.PayrollItem;
import com.hrms.hrms_backend.entity.Payslip;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.PayrollMapper;
import com.hrms.hrms_backend.repository.EmployeeRepository;
import com.hrms.hrms_backend.repository.PayrollItemRepository;
import com.hrms.hrms_backend.repository.PayrollRepository;
import com.hrms.hrms_backend.repository.PayslipRepository;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;
import com.hrms.hrms_backend.service.interfaces.PayslipPdfServiceInterface;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.hrms.hrms_backend.dto.request.AuditLogRequestDTO;
import com.hrms.hrms_backend.service.interfaces.AuditLogServiceInterface;
import java.util.Map;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.util.UUID;
import com.hrms.hrms_backend.dto.request.BulkPayslipGenerateRequestDTO;

import java.util.List;
import com.lowagie.text.pdf.PdfPTable;

@Service
@RequiredArgsConstructor
public class PayslipPdfServiceImplementation implements PayslipPdfServiceInterface {

    private final PayrollRepository payrollRepository;
    private final EmployeeRepository employeeRepository;
    private final PayrollItemRepository payrollItemRepository;
    private final PayslipRepository payslipRepository;
    private final AuditLogServiceInterface auditLogServiceInterface;
    private final CurrentUserServiceInterface currentUserServiceInterface;


    @Value("${payslip.upload-dir}")
    private String payslipUploadDir;

    @Override
    public PayslipResponseDTO generatePayslipPdf(UUID payrollId) {

        Payroll payroll =
                payrollRepository
                        .findByReferenceIdAndDeletedAtIsNull(
                                payrollId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Payroll not found"
                                )
                        );

        Employee employee =
                employeeRepository
                        .findByReferenceIdAndDeletedAtIsNull(
                                payroll.getEmployeeId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee not found"
                                )
                        );

        List<PayrollItem> payrollItems =
                payrollItemRepository
                        .findByPayrollIdAndDeletedAtIsNull(
                                payroll.getReferenceId()
                        );

        try {
            File directory = new File(payslipUploadDir);

            if (!directory.exists()) {
                directory.mkdirs();
            }

            String fileName = "payslip_" +
                    employee.getEmployeeCode() + "_" +
                    payroll.getPayPeriodStart() + "_" +
                    payroll.getReferenceId() +
                    ".pdf";

            String filePath = payslipUploadDir + File.separator + fileName;

            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, new FileOutputStream(filePath));

            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font headingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11);

            PdfPTable earningsTable = new PdfPTable(2);
            earningsTable.setWidthPercentage(100);

            PdfPTable deductionsTable = new PdfPTable(2);
            deductionsTable.setWidthPercentage(100);

            earningsTable.addCell("Earnings");
            earningsTable.addCell("Amount");

            deductionsTable.addCell("Deductions");
            deductionsTable.addCell("Amount");

            for (PayrollItem item : payrollItems) {

                if (item.getItemType() == PayrollItem.PayrollItemType.EARNING) {

                    earningsTable.addCell(item.getComponentName());

                    earningsTable.addCell(
                            item.getAmount().toString()
                    );
                }

                if (item.getItemType() == PayrollItem.PayrollItemType.DEDUCTION) {

                    deductionsTable.addCell(item.getComponentName());

                    deductionsTable.addCell(
                            item.getAmount().toString()
                    );
                }
            }

            Paragraph title = new Paragraph("PAYSLIP", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph(" "));

            document.add(new Paragraph("Employee Details", headingFont));
            document.add(new Paragraph("Employee Name: " + employee.getFirstName() + " " +
                    (employee.getLastName() != null ? employee.getLastName() : ""), normalFont));
            document.add(new Paragraph("Employee Code: " + employee.getEmployeeCode(), normalFont));
            document.add(new Paragraph("Email: " + employee.getWorkEmail(), normalFont));

            document.add(new Paragraph(" "));

            document.add(new Paragraph("Payroll Period", headingFont));
            document.add(new Paragraph("From: " + payroll.getPayPeriodStart(), normalFont));
            document.add(new Paragraph("To: " + payroll.getPayPeriodEnd(), normalFont));

            document.add(new Paragraph(" "));

            document.add(new Paragraph("Earnings", headingFont));
            document.add(earningsTable);

            document.add(new Paragraph(" "));

            document.add(new Paragraph("Deductions", headingFont));
            document.add(deductionsTable);

            document.add(new Paragraph(" "));

            document.add(new Paragraph(
                    "Gross Salary: " + payroll.getGrossSalary(),
                    normalFont
            ));

            document.add(new Paragraph(
                    "Total Deductions: " + payroll.getTotalDeductions(),
                    normalFont
            ));

            document.add(new Paragraph(
                    "Net Salary: " + payroll.getNetSalary(),
                    normalFont
            ));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Attendance Summary", headingFont));
            document.add(new Paragraph("Present Days: " + payroll.getPresentDays(), normalFont));
            document.add(new Paragraph("Absent Days: " + payroll.getAbsentDays(), normalFont));
            document.add(new Paragraph("Paid Leave Days: " + payroll.getPaidLeaveDays(), normalFont));
            document.add(new Paragraph("Unpaid Leave Days: " + payroll.getUnpaidLeaveDays(), normalFont));
            document.add(new Paragraph("Payable Days: " + payroll.getPayableDays(), normalFont));
            document.add(new Paragraph("LOP Days: " + payroll.getLopDays(), normalFont));
            document.add(new Paragraph("Overtime Hours: " + payroll.getOvertimeHours(), normalFont));

            document.add(new Paragraph(" "));

            document.add(new Paragraph("This is a system generated payslip.", normalFont));

            document.close();

            Payslip payslip = payslipRepository
                    .findByPayrollIdAndDeletedAtIsNull(payroll.getReferenceId())
                    .orElse(Payslip.builder()
                            .organizationId(payroll.getOrganizationId())
                            .branchId(payroll.getBranchId())
                            .payrollId(payroll.getReferenceId())
                            .createdAt(LocalDateTime.now())
                            .createdBy(
                                    currentUserServiceInterface.getCurrentUserId()
                            )
                            .build()
                    );

            payslip.setFilePath(filePath);
            payslip.setGeneratedAt(LocalDateTime.now());

            Payslip savedPayslip = payslipRepository.save(payslip);

            auditLogServiceInterface.createAuditLog(
                    AuditLogRequestDTO.builder()
                            .organizationId(savedPayslip.getOrganizationId())
                            .branchId(savedPayslip.getBranchId())
                            .performerId(
                                    currentUserServiceInterface.getCurrentUserId()
                            )
                            .actionType("GENERATE")
                            .tableName("payslip")
                            .recordId(savedPayslip.getReferenceId())
                            .oldValues(Map.of())
                            .newValues(Map.of(
                                    "payrollId", savedPayslip.getPayrollId().toString(),
                                    "filePath", savedPayslip.getFilePath()
                            ))
                            .build()
            );

            return PayrollMapper.toPayslipResponse(savedPayslip);

        } catch (Exception exception) {
            throw new RuntimeException("Failed to generate payslip PDF: " + exception.getMessage());
        }
    }

    @Override
    public List<PayslipResponseDTO> generateBulkPayslips(
            BulkPayslipGenerateRequestDTO requestDTO
    ) {

        List<Payroll> payrolls =
                payrollRepository
                        .findByOrganizationIdAndBranchIdAndPayPeriodStartAndPayPeriodEndAndStatusAndDeletedAtIsNull(
                                requestDTO.getOrganizationId(),
                                requestDTO.getBranchId(),
                                requestDTO.getPayPeriodStart(),
                                requestDTO.getPayPeriodEnd(),
                                Payroll.PayrollStatus.LOCKED
                        );

        return payrolls.stream()
                .map(payroll ->
                        generatePayslipPdf(payroll.getReferenceId())
                )
                .toList();
    }
}
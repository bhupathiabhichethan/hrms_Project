package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.service.interfaces.EmailServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class EmailServiceImplementation
        implements EmailServiceInterface {

    private final JavaMailSender javaMailSender;


    @Override
    public void sendEmail(
            String to,
            String subject,
            String body
    ) {

        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setFrom(
                "bhupathiabhichethan@gmail.com"
        );

        message.setTo(to);

        message.setSubject(subject);

        message.setText(body);

        javaMailSender.send(message);
    }
    @Override
    public void sendOtpEmail(
            String email,
            String otp
    ) {

        sendEmail(
                email,
                "HRMS Password Reset OTP",
                "Dear Employee,\n\n"
                        + "Your OTP for password reset is: "
                        + otp
                        + "\n\n"
                        + "This OTP is valid for 10 minutes.\n\n"
                        + "Regards,\n"
                        + "HRMS Team"
        );
    }

    @Override
    public void sendDocumentSubmissionRequestEmail(
            String email,
            String candidateName
    ) {

        sendEmail(
                email,
                "Document Submission Required for Onboarding",
                "Dear " + candidateName + ",\n\n"
                        + "Congratulations and welcome to our organization.\n\n"
                        + "As part of your onboarding process, please submit the following documents:\n\n"
                        + "• Aadhaar Card\n"
                        + "• PAN Card\n"
                        + "• Passport Size Photograph\n"
                        + "• Educational Certificates\n"
                        + "• Previous Employment Documents\n"
                        + "• Bank Account Details\n\n"
                        + "Please submit the documents within 5 working days.\n\n"
                        + "Regards,\n"
                        + "HR Team"
        );
    }

    @Override
    public void sendOnboardingStartedEmail(
            String email,
            String candidateName,
            LocalDate joiningDate,
            LocalDate orientationDate
    ) {

        sendEmail(
                email,
                "Your Onboarding Process Has Started",
                "Dear " + candidateName + ",\n\n"
                        + "We are pleased to inform you that your onboarding process has officially started.\n\n"
                        + "Joining Date: " + joiningDate + "\n"
                        + "Orientation Date: " + orientationDate + "\n\n"
                        + "Please complete all required onboarding activities and document submissions before your joining date.\n\n"
                        + "Regards,\n"
                        + "HR Team"
        );
    }

    @Override
    public void sendOnboardingTaskAssignedEmail(
            String email,
            String employeeName,
            String taskName,
            String description,
            String dueDate
    ) {

        sendEmail(
                email,
                "New Onboarding Task Assigned",
                "Dear " + employeeName + ",\n\n"
                        + "A new onboarding task has been assigned to you.\n\n"
                        + "Task Name: " + taskName + "\n"
                        + "Description: " + description + "\n"
                        + "Due Date: " + dueDate + "\n\n"
                        + "Please complete the task before the due date.\n\n"
                        + "Regards,\n"
                        + "HR Team"
        );
    }

    @Override
    public void sendOnboardingCompletedEmail(
            String email,
            String candidateName
    ) {

        sendEmail(
                email,
                "Onboarding Completed Successfully",
                "Dear " + candidateName + ",\n\n"
                        + "Congratulations.\n\n"
                        + "Your onboarding process has been completed successfully.\n\n"
                        + "All onboarding activities and verifications have been completed.\n\n"
                        + "Our HR team will contact you shortly regarding further formalities.\n\n"
                        + "We look forward to having you onboard.\n\n"
                        + "Regards,\n"
                        + "HR Team"
        );
    }
    @Override
    public void sendEmployeeCredentialsEmail(
            String email,
            String employeeName,
            String loginEmail,
            String temporaryPassword
    ) {

        sendEmail(
                email,
                "Welcome to HRMS",
                "Dear " + employeeName + ",\n\n"
                        + "Your employee account has been created.\n\n"
                        + "Login Email: " + loginEmail + "\n"
                        + "Temporary Password: " + temporaryPassword + "\n\n"
                        + "Please login and change your password immediately.\n\n"
                        + "Regards,\n"
                        + "HR Team"
        );
    }

    @Override
    public void sendLeaveAppliedEmail(
            String managerEmail,
            String employeeName,
            String leaveType,
            String startDate,
            String endDate
    ) {

        sendEmail(
                managerEmail,
                "New Leave Request Submitted",
                "Dear Manager,\n\n"
                        + employeeName
                        + " has submitted a leave request.\n\n"
                        + "Leave Type: " + leaveType + "\n"
                        + "From: " + startDate + "\n"
                        + "To: " + endDate + "\n\n"
                        + "Please review the request in HRMS.\n\n"
                        + "Regards,\n"
                        + "HRMS Team"
        );
    }

    @Override
    public void sendLeaveApprovedEmail(
            String employeeEmail,
            String leaveType,
            String startDate,
            String endDate
    ) {

        sendEmail(
                employeeEmail,
                "Leave Request Approved",
                "Dear Employee,\n\n"
                        + "Your leave request has been approved.\n\n"
                        + "Leave Type: " + leaveType + "\n"
                        + "From: " + startDate + "\n"
                        + "To: " + endDate + "\n\n"
                        + "Regards,\n"
                        + "HRMS Team"
        );
    }

    @Override
    public void sendLeaveRejectedEmail(
            String employeeEmail,
            String leaveType,
            String startDate,
            String endDate,
            String remarks
    ) {

        sendEmail(
                employeeEmail,
                "Leave Request Rejected",
                "Dear Employee,\n\n"
                        + "Your leave request has been rejected.\n\n"
                        + "Leave Type: " + leaveType + "\n"
                        + "From: " + startDate + "\n"
                        + "To: " + endDate + "\n"
                        + "Reviewer Remarks: "
                        + (remarks != null ? remarks : "N/A")
                        + "\n\n"
                        + "Regards,\n"
                        + "HRMS Team"
        );
    }

    @Override
    public void sendLeaveCancelledEmail(
            String employeeEmail,
            String leaveType,
            String startDate,
            String endDate
    ) {

        sendEmail(
                employeeEmail,
                "Leave Request Cancelled",
                "Dear Employee,\n\n"
                        + "Your leave request has been cancelled successfully.\n\n"
                        + "Leave Type: " + leaveType + "\n"
                        + "From: " + startDate + "\n"
                        + "To: " + endDate + "\n\n"
                        + "Regards,\n"
                        + "HRMS Team"
        );
    }

    @Override
    public void sendPayrollProcessedEmail(
            String email,
            String employeeName,
            String netSalary,
            String payPeriod
    ) {

        sendEmail(
                email,
                "Payroll Processed",
                "Dear " + employeeName + ",\n\n"
                        + "Your payroll has been processed successfully.\n\n"
                        + "Pay Period: " + payPeriod + "\n"
                        + "Net Salary: ₹" + netSalary + "\n\n"
                        + "Payslip is now available in HRMS.\n\n"
                        + "Regards,\n"
                        + "HR Team"
        );
    }

    @Override
    public void sendPayrollPaidEmail(
            String email,
            String employeeName,
            String netSalary,
            String bankReferenceNo
    ) {

        sendEmail(
                email,
                "Salary Credited",
                "Dear " + employeeName + ",\n\n"
                        + "Your salary has been credited successfully.\n\n"
                        + "Net Salary: ₹" + netSalary + "\n"
                        + "Bank Reference No: " + bankReferenceNo + "\n\n"
                        + "Regards,\n"
                        + "HR Team"
        );
    }
    @Override
    public void sendGoalAssignedEmail(
            String email,
            String employeeName,
            String goalTitle,
            String dueDate
    ) {

        sendEmail(
                email,
                "New Goal Assigned",
                "Dear " + employeeName + ",\n\n"
                        + "A new goal has been assigned to you.\n\n"
                        + "Goal: " + goalTitle + "\n"
                        + "Due Date: " + dueDate + "\n\n"
                        + "Please review the goal in HRMS.\n\n"
                        + "Regards,\n"
                        + "HR Team"
        );
    }
    @Override
    public void sendPerformanceReviewAssignedEmail(
            String email,
            String employeeName,
            String reviewCycleName
    ) {

        sendEmail(
                email,
                "Performance Review Assigned",
                "Dear " + employeeName + ",\n\n"
                        + "A performance review has been assigned to you.\n\n"
                        + "Review Cycle: " + reviewCycleName + "\n\n"
                        + "Please complete your self review in HRMS.\n\n"
                        + "Regards,\n"
                        + "HR Team"
        );
    }
    @Override
    public void sendSelfReviewSubmittedEmail(
            String managerEmail,
            String employeeName
    ) {

        sendEmail(
                managerEmail,
                "Self Review Submitted",
                "Dear Manager,\n\n"
                        + employeeName
                        + " has submitted a self review.\n\n"
                        + "Please complete manager evaluation in HRMS.\n\n"
                        + "Regards,\n"
                        + "HR Team"
        );
    }
    @Override
    public void sendPerformanceReviewFinalizedEmail(
            String employeeEmail,
            String employeeName,
            String finalRating,
            String ratingBand
    ) {

        sendEmail(
                employeeEmail,
                "Performance Review Finalized",
                "Dear " + employeeName + ",\n\n"
                        + "Your performance review has been finalized.\n\n"
                        + "Final Rating: " + finalRating + "\n"
                        + "Rating Band: " + ratingBand + "\n\n"
                        + "Please login to HRMS for details.\n\n"
                        + "Regards,\n"
                        + "HR Team"
        );
    }
    @Override
    public void sendDevelopmentPlanAssignedEmail(
            String email,
            String employeeName,
            String planTitle,
            String targetDate
    ) {

        sendEmail(
                email,
                "Development Plan Assigned",
                "Dear " + employeeName + ",\n\n"
                        + "A development plan has been assigned to you.\n\n"
                        + "Plan: " + planTitle + "\n"
                        + "Target Completion Date: " + targetDate + "\n\n"
                        + "Regards,\n"
                        + "HR Team"
        );
    }

    @Override
    public void sendDocumentUploadedEmail(
            String email,
            String employeeName,
            String documentType,
            String documentName
    ) {

        sendEmail(
                email,
                "Document Uploaded Successfully",
                "Dear " + employeeName + ",\n\n"
                        + "Your document has been uploaded successfully.\n\n"
                        + "Document Type: " + documentType + "\n"
                        + "Document Name: " + documentName + "\n\n"
                        + "The document is awaiting HR verification.\n\n"
                        + "Regards,\n"
                        + "HR Team"
        );
    }

    @Override
    public void sendDocumentVerifiedEmail(
            String email,
            String employeeName,
            String documentType,
            String remarks
    ) {

        sendEmail(
                email,
                "Document Verified",
                "Dear " + employeeName + ",\n\n"
                        + "Your document has been verified successfully.\n\n"
                        + "Document Type: " + documentType + "\n"
                        + "Remarks: "
                        + (remarks != null ? remarks : "Verified")
                        + "\n\n"
                        + "Regards,\n"
                        + "HR Team"
        );
    }

    @Override
    public void sendDocumentRejectedEmail(
            String email,
            String employeeName,
            String documentType,
            String remarks
    ) {

        sendEmail(
                email,
                "Document Rejected",
                "Dear " + employeeName + ",\n\n"
                        + "Your document has been rejected.\n\n"
                        + "Document Type: " + documentType + "\n"
                        + "Remarks: "
                        + (remarks != null ? remarks : "Please re-upload document")
                        + "\n\n"
                        + "Please upload a corrected document.\n\n"
                        + "Regards,\n"
                        + "HR Team"
        );
    }

    @Override
    public void sendDocumentExpiryReminderEmail(
            String email,
            String employeeName,
            String documentType,
            String expiryDate
    ) {

        sendEmail(
                email,
                "Document Expiry Reminder",
                "Dear " + employeeName + ",\n\n"
                        + "Your document is nearing expiry.\n\n"
                        + "Document Type: " + documentType + "\n"
                        + "Expiry Date: " + expiryDate + "\n\n"
                        + "Please upload a renewed document before the expiry date.\n\n"
                        + "Regards,\n"
                        + "HR Team"
        );
    }

    @Override
    public void sendProbationEndingReminderEmail(
            String hrName,
            String employeeName,
            String employeeCode,
            String probationEndDate,
            String hrEmail
    ) {

        sendEmail(
                hrEmail,
                "Probation Period Ending Soon",
                "Dear " + hrName + ",\n\n"
                        + "Employee "
                        + employeeName
                        + " ("
                        + employeeCode
                        + ") will complete probation on "
                        + probationEndDate
                        + ".\n\n"
                        + "Please review and take appropriate action.\n\n"
                        + "Regards,\n"
                        + "HRMS Team"
        );
    }

    @Override
    public void sendAttendanceMarkedAbsentEmail(
            String employeeEmail,
            String employeeName,
            String attendanceDate
    ) {

        sendEmail(
                employeeEmail,
                "Attendance Marked Absent",
                "Dear "
                        + employeeName
                        + ",\n\n"
                        + "Your attendance for "
                        + attendanceDate
                        + " has been marked as ABSENT because no attendance activity was found.\n\n"
                        + "If this is incorrect, please submit an attendance regularization request.\n\n"
                        + "Regards,\nHR Team"
        );
    }

    @Override
    public void sendAttendanceRegularizationSubmittedEmail(
            String managerEmail,
            String employeeName,
            String attendanceDate
    ) {

        sendEmail(
                managerEmail,
                "Attendance Regularization Request Submitted",
                "Dear Manager,\n\n"
                        + employeeName
                        + " has submitted an attendance regularization request for "
                        + attendanceDate
                        + ".\n\n"
                        + "Please review the request in HRMS.\n\n"
                        + "Regards,\n"
                        + "HRMS Team"
        );
    }

    @Override
    public void sendMissingPunchOutEmail(
            String employeeEmail,
            String employeeName,
            String attendanceDate
    ) {

        sendEmail(
                employeeEmail,
                "Missing Punch-Out Detected",
                "Dear "
                        + employeeName
                        + ",\n\n"
                        + "A punch-in was recorded for "
                        + attendanceDate
                        + " but no punch-out was found.\n\n"
                        + "Please submit an attendance regularization request if required.\n\n"
                        + "Regards,\nHR Team"
        );
    }
    @Override
    public void sendAttendanceOvertimeEmail(
            String employeeEmail,
            String employeeName,
            String attendanceDate,
            String overtimeHours
    ) {

        sendEmail(
                employeeEmail,
                "Overtime Recorded",
                "Dear "
                        + employeeName
                        + ",\n\n"
                        + "You have recorded "
                        + overtimeHours
                        + " hours of overtime on "
                        + attendanceDate
                        + ".\n\n"
                        + "Regards,\nHR Team"
        );
    }

    @Override
    public void sendAttendanceRegularizationApprovedEmail(
            String employeeEmail,
            String employeeName,
            String attendanceDate
    ) {

        sendEmail(
                employeeEmail,
                "Attendance Regularization Approved",
                "Dear " + employeeName + ",\n\n"
                        + "Your attendance regularization request for "
                        + attendanceDate
                        + " has been approved.\n\n"
                        + "Regards,\n"
                        + "HRMS Team"
        );
    }

    @Override
    public void sendAttendanceRegularizationRejectedEmail(
            String employeeEmail,
            String employeeName,
            String attendanceDate,
            String remarks
    ) {

        sendEmail(
                employeeEmail,
                "Attendance Regularization Rejected",
                "Dear " + employeeName + ",\n\n"
                        + "Your attendance regularization request for "
                        + attendanceDate
                        + " has been rejected.\n\n"
                        + "Reviewer Remarks: "
                        + (remarks == null ? "N/A" : remarks)
                        + "\n\n"
                        + "Regards,\n"
                        + "HRMS Team"
        );
    }

    @Override
    public void sendSeparationRequestSubmittedEmail(
            String managerEmail,
            String employeeName,
            String separationType,
            String requestedLastWorkingDate
    ) {

        sendEmail(
                managerEmail,
                "New Separation Request Submitted",
                "Dear Manager,\n\n"
                        + employeeName
                        + " has submitted a "
                        + separationType
                        + " request.\n\n"
                        + "Requested Last Working Date: "
                        + requestedLastWorkingDate
                        + "\n\nPlease review it in HRMS.\n\nRegards,\nHRMS Team"
        );
    }

    @Override
    public void sendSeparationManagerApprovedEmail(
            String employeeEmail,
            String employeeName,
            String approvedLastWorkingDate
    ) {

        sendEmail(
                employeeEmail,
                "Separation Request Approved By Manager",
                "Dear " + employeeName + ",\n\n"
                        + "Your separation request has been approved by your manager.\n\n"
                        + "Approved Last Working Date: "
                        + approvedLastWorkingDate
                        + "\n\nRegards,\nHRMS Team"
        );
    }

    @Override
    public void sendSeparationRejectedEmail(
            String employeeEmail,
            String employeeName,
            String comments
    ) {

        sendEmail(
                employeeEmail,
                "Separation Request Rejected",
                "Dear " + employeeName + ",\n\n"
                        + "Your separation request has been rejected.\n\n"
                        + "Comments: "
                        + (comments != null ? comments : "N/A")
                        + "\n\nRegards,\nHRMS Team"
        );
    }

    @Override
    public void sendSeparationHrApprovedEmail(
            String employeeEmail,
            String employeeName,
            String approvedLastWorkingDate
    ) {

        sendEmail(
                employeeEmail,
                "Separation Request Approved By HR",
                "Dear " + employeeName + ",\n\n"
                        + "Your separation request has been approved by HR.\n\n"
                        + "Last Working Date: "
                        + approvedLastWorkingDate
                        + "\n\nRegards,\nHRMS Team"
        );
    }

    @Override
    public void sendExitCompletedEmail(
            String employeeEmail,
            String employeeName,
            String lastWorkingDate
    ) {

        sendEmail(
                employeeEmail,
                "Exit Process Completed",
                "Dear " + employeeName + ",\n\n"
                        + "Your exit process has been completed successfully.\n\n"
                        + "Last Working Date: "
                        + lastWorkingDate
                        + "\n\nWe wish you success in your future endeavors.\n\n"
                        + "Regards,\nHRMS Team"
        );
    }

    @Override
    public void sendAssetAssignedEmail(
            String email,
            String employeeName,
            String assetName,
            String assetCode
    ) {

        sendEmail(
                email,
                "Asset Assigned",
                "Dear " + employeeName + ",\n\n"
                        + "A company asset has been assigned to you.\n\n"
                        + "Asset Name: " + assetName + "\n"
                        + "Asset Code: " + assetCode + "\n\n"
                        + "Please take proper care of the asset.\n\n"
                        + "Regards,\n"
                        + "HRMS Team"
        );
    }

    @Override
    public void sendAssetReturnRequestSubmittedEmail(
            String hrEmail,
            String employeeName,
            String assetName,
            String returnDate
    ) {

        sendEmail(
                hrEmail,
                "Asset Return Request Submitted",
                "Dear HR,\n\n"
                        + employeeName
                        + " has submitted an asset return request.\n\n"
                        + "Asset: " + assetName + "\n"
                        + "Requested Return Date: " + returnDate + "\n\n"
                        + "Please review the request in HRMS.\n\n"
                        + "Regards,\n"
                        + "HRMS Team"
        );
    }

    @Override
    public void sendAssetReturnApprovedEmail(
            String email,
            String employeeName,
            String assetName
    ) {

        sendEmail(
                email,
                "Asset Return Request Approved",
                "Dear " + employeeName + ",\n\n"
                        + "Your asset return request has been approved.\n\n"
                        + "Asset: " + assetName + "\n\n"
                        + "Regards,\n"
                        + "HRMS Team"
        );
    }

    @Override
    public void sendAssetReturnRejectedEmail(
            String email,
            String employeeName,
            String assetName,
            String remarks
    ) {

        sendEmail(
                email,
                "Asset Return Request Rejected",
                "Dear " + employeeName + ",\n\n"
                        + "Your asset return request has been rejected.\n\n"
                        + "Asset: " + assetName + "\n"
                        + "Remarks: "
                        + (remarks != null ? remarks : "N/A")
                        + "\n\n"
                        + "Regards,\n"
                        + "HRMS Team"
        );
    }

    @Override
    public void sendAssetReturnCompletedEmail(
            String email,
            String employeeName,
            String assetName
    ) {

        sendEmail(
                email,
                "Asset Return Completed",
                "Dear " + employeeName + ",\n\n"
                        + "Asset return process completed successfully.\n\n"
                        + "Asset: " + assetName + "\n\n"
                        + "Thank you.\n\n"
                        + "Regards,\n"
                        + "HRMS Team"
        );
    }

    @Override
    public void sendProfileUpdateRequestSubmittedEmail(
            String hrEmail,
            String employeeName
    ) {

        sendEmail(
                hrEmail,
                "Profile Update Request Submitted",
                "Employee "
                        + employeeName
                        + " has submitted a profile update request.\n\n"
                        + "Please review it in HRMS."
        );
    }

    @Override
    public void sendProfileUpdateApprovedEmail(
            String employeeEmail,
            String employeeName
    ) {

        sendEmail(
                employeeEmail,
                "Profile Update Approved",
                "Dear "
                        + employeeName
                        + ",\n\n"
                        + "Your profile update request has been approved."
        );
    }

    @Override
    public void sendProfileUpdateRejectedEmail(
            String employeeEmail,
            String employeeName,
            String remarks
    ) {

        sendEmail(
                employeeEmail,
                "Profile Update Rejected",
                "Dear "
                        + employeeName
                        + ",\n\n"
                        + "Your profile update request has been rejected.\n\n"
                        + "Remarks: "
                        + (remarks != null ? remarks : "N/A")
        );
    }

    @Override
    public void sendPayrollCancelledEmail(
            String email,
            String employeeName,
            String reason
    ) {

        sendEmail(
                email,
                "Payroll Cancelled",
                "Dear " + employeeName + ",\n\n"
                        + "Your payroll has been cancelled.\n\n"
                        + "Reason: " + reason + "\n\n"
                        + "Please contact HR for more details.\n\n"
                        + "Regards,\nHR Team"
        );
    }
}

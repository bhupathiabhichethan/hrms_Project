package com.hrms.hrms_backend.service.interfaces;

import java.time.LocalDate;

public interface EmailServiceInterface {

    void sendEmail(
            String to,
            String subject,
            String body
    );

    void sendOtpEmail(
            String email,
            String otp
    );

    void sendDocumentSubmissionRequestEmail(
            String email,
            String candidateName
    );

    void sendOnboardingStartedEmail(
            String email,
            String candidateName,
            LocalDate joiningDate,
            LocalDate orientationDate
    );

    void sendOnboardingTaskAssignedEmail(
            String email,
            String employeeName,
            String taskName,
            String description,
            String dueDate
    );

    void sendOnboardingCompletedEmail(
            String email,
            String candidateName
    );

    void sendEmployeeCredentialsEmail(
            String email,
            String employeeName,
            String loginEmail,
            String temporaryPassword
    );

    void sendLeaveAppliedEmail(
            String managerEmail,
            String employeeName,
            String leaveType,
            String startDate,
            String endDate
    );

    void sendLeaveApprovedEmail(
            String employeeEmail,
            String leaveType,
            String startDate,
            String endDate
    );

    void sendLeaveRejectedEmail(
            String employeeEmail,
            String leaveType,
            String startDate,
            String endDate,
            String remarks
    );

    void sendLeaveCancelledEmail(
            String employeeEmail,
            String leaveType,
            String startDate,
            String endDate
    );

    void sendPayrollProcessedEmail(
            String email,
            String employeeName,
            String netSalary,
            String payPeriod
    );

    void sendPayrollPaidEmail(
            String email,
            String employeeName,
            String netSalary,
            String bankReferenceNo
    );
    void sendGoalAssignedEmail(
            String email,
            String employeeName,
            String goalTitle,
            String dueDate
    );

    void sendPerformanceReviewAssignedEmail(
            String email,
            String employeeName,
            String reviewCycleName
    );

    void sendSelfReviewSubmittedEmail(
            String managerEmail,
            String employeeName
    );

    void sendPerformanceReviewFinalizedEmail(
            String employeeEmail,
            String employeeName,
            String finalRating,
            String ratingBand
    );

    void sendDevelopmentPlanAssignedEmail(
            String email,
            String employeeName,
            String planTitle,
            String targetDate
    );
    void sendDocumentUploadedEmail(
            String email,
            String employeeName,
            String documentType,
            String documentName
    );

    void sendDocumentVerifiedEmail(
            String email,
            String employeeName,
            String documentType,
            String remarks
    );

    void sendDocumentRejectedEmail(
            String email,
            String employeeName,
            String documentType,
            String remarks
    );
    void sendDocumentExpiryReminderEmail(
            String email,
            String employeeName,
            String documentType,
            String expiryDate
    );

    void sendProbationEndingReminderEmail(
            String hrName,
            String employeeName,
            String employeeCode,
            String probationEndDate,
            String hrEmail
    );

    void sendAttendanceMarkedAbsentEmail(
            String employeeEmail,
            String employeeName,
            String attendanceDate
    );

    void sendMissingPunchOutEmail(
            String employeeEmail,
            String employeeName,
            String attendanceDate
    );

    void sendAttendanceOvertimeEmail(
            String employeeEmail,
            String employeeName,
            String attendanceDate,
            String overtimeHours
    );

    void sendAttendanceRegularizationSubmittedEmail(
            String managerEmail,
            String employeeName,
            String attendanceDate
    );

    void sendAttendanceRegularizationApprovedEmail(
            String employeeEmail,
            String employeeName,
            String attendanceDate
    );

    void sendAttendanceRegularizationRejectedEmail(
            String employeeEmail,
            String employeeName,
            String attendanceDate,
            String remarks
    );
    void sendSeparationRequestSubmittedEmail(
            String managerEmail,
            String employeeName,
            String separationType,
            String requestedLastWorkingDate
    );

    void sendSeparationManagerApprovedEmail(
            String employeeEmail,
            String employeeName,
            String approvedLastWorkingDate
    );

    void sendSeparationRejectedEmail(
            String employeeEmail,
            String employeeName,
            String comments
    );

    void sendSeparationHrApprovedEmail(
            String employeeEmail,
            String employeeName,
            String approvedLastWorkingDate
    );

    void sendExitCompletedEmail(
            String employeeEmail,
            String employeeName,
            String lastWorkingDate
    );

    void sendAssetAssignedEmail(
            String email,
            String employeeName,
            String assetName,
            String assetCode
    );

    void sendAssetReturnRequestSubmittedEmail(
            String hrEmail,
            String employeeName,
            String assetName,
            String returnDate
    );

    void sendAssetReturnApprovedEmail(
            String email,
            String employeeName,
            String assetName
    );

    void sendAssetReturnRejectedEmail(
            String email,
            String employeeName,
            String assetName,
            String remarks
    );

    void sendAssetReturnCompletedEmail(
            String email,
            String employeeName,
            String assetName
    );



    void sendProfileUpdateRequestSubmittedEmail(
            String hrEmail,
            String employeeName
    );

    void sendProfileUpdateApprovedEmail(
            String employeeEmail,
            String employeeName
    );

    void sendProfileUpdateRejectedEmail(
            String employeeEmail,
            String employeeName,
            String remarks
    );

    void sendPayrollCancelledEmail(
            String email,
            String employeeName,
            String reason
    );
}
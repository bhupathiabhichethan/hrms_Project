package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.dto.response.LeaveRequestResponseDTO;
import com.hrms.hrms_backend.dto.response.PayslipResponseDTO;
import org.springframework.core.io.Resource;
import org.springframework.security.core.Authentication;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import com.hrms.hrms_backend.dto.response.NotificationResponseDTO;
import org.springframework.web.multipart.MultipartFile;

public interface ESSServiceInterface {

    EmployeeResponseDTO getMyProfile();

    List<AttendanceResponseDTO> getMyAttendance();

    List<AttendanceRegularizationResponseDTO>
    getMyRegularizations();

    AttendanceRegularizationResponseDTO
    createMyRegularization(
            AttendanceRegularizationRequestDTO requestDTO
    );

    List<LeaveBalanceResponseDTO> getMyLeaveBalance();

    LeaveRequestResponseDTO applyLeave(ESSLeaveApplyRequestDTO requestDTO);

    List<LeaveRequestResponseDTO> getMyLeaves();

    List<PayrollResponseDTO> getMyPayrolls();

    List<PayslipResponseDTO> getMyPayslips();

    PayslipResponseDTO getMyPayslipById(UUID payslipId);

    Resource downloadMyPayslip(UUID payslipId);

//    PayrollResponseDTO getMyLatestPayroll();
//
//    PayslipResponseDTO getMyLatestPayslip();

    EmployeeDashboardResponseDTO getMyDashboard();

    List<EmployeeDocumentResponseDTO> getMyDocuments();

    EmployeeDocumentResponseDTO uploadMyDocument(
            EmployeeDocumentRequestDTO requestDTO,
            MultipartFile file
    );

    Resource downloadMyDocument(
            UUID documentId
    );

    List<EmployeeDocumentResponseDTO> getMyCurrentDocuments();

    ProfileUpdateResponseDTO createMyProfileUpdateRequest(
            ProfileUpdateRequestDTO requestDTO
    );

    List<ProfileUpdateResponseDTO> getMyProfileUpdateRequests();

    List<EmergencyContactResponseDTO> getMyEmergencyContacts();

    EmergencyContactResponseDTO createMyEmergencyContact(
            EmergencyContactRequestDTO requestDTO
    );

    EmergencyContactResponseDTO updateMyEmergencyContact(
            UUID contactId,
            EmergencyContactRequestDTO requestDTO
    );

    EmergencyContactResponseDTO deleteMyEmergencyContact(
            UUID contactId
    );

    List<AssetAssignmentResponseDTO> getMyAssets();
    AssetReturnRequestResponseDTO createMyAssetReturnRequest(
            AssetReturnRequestCreateDTO dto
    );

    List<AssetReturnRequestResponseDTO>
    getMyAssetReturnRequests();



    SeparationResponseDTO createMySeparationRequest(
            SeparationRequestDTO requestDTO
    );

    List<SeparationResponseDTO> getMySeparationRequests();

    AttendanceResponseDTO punchAttendance(
            ESSAttendancePunchRequestDTO dto,
            Authentication authentication
    );

    List<NotificationResponseDTO> getMyNotifications();

    List<NotificationResponseDTO> getMyUnreadNotifications();

    NotificationResponseDTO markMyNotificationAsRead(
            UUID notificationId
    );


    AttendanceSummaryResponseDTO getMyAttendanceSummary(
            LocalDate startDate,
            LocalDate endDate
    );

    LeaveRequestResponseDTO cancelMyLeave(UUID leaveRequestId);

    List<GoalResponseDTO> getMyGoals();

    GoalResponseDTO updateMyGoalProgress(
            UUID goalId,
            GoalProgressUpdateRequestDTO requestDTO
    );

    List<PerformanceReviewResponseDTO>
    getMyPerformanceReviews();


    PerformanceReviewResponseDTO getMyPerformanceReview(
            UUID reviewId
    );

    PerformanceReviewResponseDTO submitMySelfReview(
            UUID reviewId,
            PerformanceReviewWorkflowRequestDTO requestDTO
    );

    List<FeedbackResponseDTO> getMyFeedback();

    List<DevelopmentPlanResponseDTO> getMyDevelopmentPlans();


    EmployeePerformanceDashboardResponseDTO
    getMyPerformanceDashboard();
}

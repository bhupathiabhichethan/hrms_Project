package com.hrms.hrms_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.service.interfaces.ESSServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.hrms.hrms_backend.dto.response.EmployeeDashboardResponseDTO;
import com.hrms.hrms_backend.dto.request.ESSAttendancePunchRequestDTO;
import com.hrms.hrms_backend.dto.response.AttendanceResponseDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import com.hrms.hrms_backend.dto.response.EmployeeDocumentResponseDTO;
import com.hrms.hrms_backend.dto.response.ProfileUpdateResponseDTO;
import com.hrms.hrms_backend.dto.response.AssetAssignmentResponseDTO;
import com.hrms.hrms_backend.dto.response.NotificationResponseDTO;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/ess")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER','HR','ADMIN')")
public class ESSController {

    private final ESSServiceInterface essServiceInterface;

    @GetMapping("/my-profile")
    public EmployeeResponseDTO getMyProfile() {
        return essServiceInterface.getMyProfile();
    }

    @GetMapping("/my-attendance")
    public List<AttendanceResponseDTO> getMyAttendance() {
        return essServiceInterface.getMyAttendance();
    }


    @GetMapping("/my-regularizations")
    public List<AttendanceRegularizationResponseDTO>
    getMyRegularizations() {

        return essServiceInterface.getMyRegularizations();
    }

    @PostMapping("/my-regularizations")
    public AttendanceRegularizationResponseDTO
    createMyRegularization(
            @RequestBody
            AttendanceRegularizationRequestDTO requestDTO
    ) {

        return essServiceInterface
                .createMyRegularization(requestDTO);
    }

    @GetMapping("/my-leave-balance")
    public List<LeaveBalanceResponseDTO> getMyLeaveBalance() {
        return essServiceInterface.getMyLeaveBalance();
    }

    @PostMapping("/apply-leave")
    public LeaveRequestResponseDTO applyLeave(
            @RequestBody ESSLeaveApplyRequestDTO requestDTO
    ) {
        return essServiceInterface.applyLeave(requestDTO);
    }

    @GetMapping("/my-leaves")
    public List<LeaveRequestResponseDTO> getMyLeaves() {
        return essServiceInterface.getMyLeaves();
    }

    @GetMapping("/my-payrolls")
    public List<PayrollResponseDTO> getMyPayrolls() {
        return essServiceInterface.getMyPayrolls();
    }

    @GetMapping("/my-payslips")
    public List<PayslipResponseDTO> getMyPayslips() {
        return essServiceInterface.getMyPayslips();
    }

    @GetMapping("/my-payslips/{payslipId}")
    public PayslipResponseDTO getMyPayslipById(@PathVariable UUID payslipId) {
        return essServiceInterface.getMyPayslipById(payslipId);
    }

    @GetMapping("/my-payslips/{payslipId}/download")
    public ResponseEntity<Resource> downloadMyPayslip(
            @PathVariable UUID payslipId
    ) {
        Resource resource = essServiceInterface.downloadMyPayslip(payslipId);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\""
                )
                .body(resource);
    }

    @GetMapping("/dashboard")
    public EmployeeDashboardResponseDTO getMyDashboard() {
        return essServiceInterface.getMyDashboard();
    }

    @GetMapping("/my-documents")
    public List<EmployeeDocumentResponseDTO> getMyDocuments() {
        return essServiceInterface.getMyDocuments();
    }

    @PostMapping(
            value = "/my-documents/upload",
            consumes = {"multipart/form-data"}
    )
    public EmployeeDocumentResponseDTO uploadMyDocument(

            @RequestPart("document")
            String documentJson,

            @RequestPart("file")
            MultipartFile file
    ) {

        try {

            ObjectMapper objectMapper =
                    new ObjectMapper();

            objectMapper.registerModule(
                    new JavaTimeModule()
            );

            EmployeeDocumentRequestDTO requestDTO =
                    objectMapper.readValue(
                            documentJson,
                            EmployeeDocumentRequestDTO.class
                    );

            return essServiceInterface.uploadMyDocument(
                    requestDTO,
                    file
            );

        } catch (Exception exception) {

            throw new RuntimeException(
                    exception.getMessage()
            );
        }
    }

    @GetMapping("/my-documents/current")
    public List<EmployeeDocumentResponseDTO> getMyCurrentDocuments() {
        return essServiceInterface.getMyCurrentDocuments();
    }

    @PostMapping("/profile-update-requests")
    public ProfileUpdateResponseDTO createMyProfileUpdateRequest(
            @RequestBody ProfileUpdateRequestDTO requestDTO
    ) {
        return essServiceInterface
                .createMyProfileUpdateRequest(requestDTO);
    }

    @GetMapping("/profile-update-requests")
    public List<ProfileUpdateResponseDTO> getMyProfileUpdateRequests() {
        return essServiceInterface
                .getMyProfileUpdateRequests();
    }

    @GetMapping("/my-emergency-contacts")
    public List<EmergencyContactResponseDTO> getMyEmergencyContacts() {
        return essServiceInterface.getMyEmergencyContacts();
    }

    @PostMapping("/my-emergency-contacts")
    public EmergencyContactResponseDTO createMyEmergencyContact(
            @RequestBody EmergencyContactRequestDTO requestDTO
    ) {
        return essServiceInterface.createMyEmergencyContact(requestDTO);
    }

    @PutMapping("/my-emergency-contacts/{contactId}")
    public EmergencyContactResponseDTO updateMyEmergencyContact(
            @PathVariable UUID contactId,
            @RequestBody EmergencyContactRequestDTO requestDTO
    ) {
        return essServiceInterface.updateMyEmergencyContact(
                contactId,
                requestDTO
        );
    }

    @DeleteMapping("/my-emergency-contacts/{contactId}")
    public EmergencyContactResponseDTO deleteMyEmergencyContact(
            @PathVariable UUID contactId
    ) {
        return essServiceInterface.deleteMyEmergencyContact(contactId);
    }

    @GetMapping("/my-assets")
    public List<AssetAssignmentResponseDTO> getMyAssets() {
        return essServiceInterface.getMyAssets();
    }
    @PostMapping("/my-assets/return-request")
    public AssetReturnRequestResponseDTO
    createMyAssetReturnRequest(
            @RequestBody AssetReturnRequestCreateDTO dto
    ) {

        return essServiceInterface
                .createMyAssetReturnRequest(dto);
    }
    @GetMapping("/my-asset-return-requests")
    public List<AssetReturnRequestResponseDTO>
    getMyAssetReturnRequests() {

        return essServiceInterface
                .getMyAssetReturnRequests();
    }


    @PostMapping("/separation-requests")
    public SeparationResponseDTO createMySeparationRequest(
            @RequestBody SeparationRequestDTO requestDTO
    ) {
        return essServiceInterface.createMySeparationRequest(requestDTO);
    }

    @GetMapping("/separation-requests")
    public List<SeparationResponseDTO> getMySeparationRequests() {
        return essServiceInterface.getMySeparationRequests();
    }

    @PostMapping("/attendance/punch")
    public AttendanceResponseDTO punchAttendance(
            @RequestBody ESSAttendancePunchRequestDTO dto,
            Authentication authentication
    ) {
        return essServiceInterface.punchAttendance(dto, authentication);
    }

    @GetMapping("/my-notifications")
    public List<NotificationResponseDTO> getMyNotifications() {
        return essServiceInterface.getMyNotifications();
    }

    @GetMapping("/my/unread-notifications")
    public List<NotificationResponseDTO> getMyUnreadNotifications() {
        return essServiceInterface.getMyUnreadNotifications();
    }

    @PutMapping("/my-notifications/{notificationId}/read")
    public NotificationResponseDTO markMyNotificationAsRead(
            @PathVariable UUID notificationId
    ) {
        return essServiceInterface
                .markMyNotificationAsRead(notificationId);
    }

    @GetMapping("/my-attendance-summary")
    public AttendanceSummaryResponseDTO getMyAttendanceSummary(

            @RequestParam LocalDate startDate,

            @RequestParam LocalDate endDate
    ) {

        return essServiceInterface
                .getMyAttendanceSummary(
                        startDate,
                        endDate
                );
    }

    @GetMapping("/performance/goals")
    public List<GoalResponseDTO> getMyGoals() {

        return essServiceInterface.getMyGoals();
    }

    @PutMapping("/performance/goals/{goalId}/progress")
    public GoalResponseDTO updateMyGoalProgress(
            @PathVariable UUID goalId,
            @RequestBody GoalProgressUpdateRequestDTO requestDTO
    ) {

        return essServiceInterface.updateMyGoalProgress(
                goalId,
                requestDTO
        );
    }

    @GetMapping("/performance/reviews")
    public List<PerformanceReviewResponseDTO>
    getMyPerformanceReviews() {

        return essServiceInterface
                .getMyPerformanceReviews();
    }

    @GetMapping("/performance/reviews/{reviewId}")
    public PerformanceReviewResponseDTO
    getMyPerformanceReview(
            @PathVariable UUID reviewId
    ) {

        return essServiceInterface
                .getMyPerformanceReview(reviewId);
    }

    @PostMapping(
            "/performance/reviews/{reviewId}/submit-self-review"
    )
    public PerformanceReviewResponseDTO submitMySelfReview(
            @PathVariable UUID reviewId,
            @RequestBody
            PerformanceReviewWorkflowRequestDTO requestDTO
    ) {

        return essServiceInterface.submitMySelfReview(
                reviewId,
                requestDTO
        );
    }

    @GetMapping("/performance/feedback")
    public List<FeedbackResponseDTO> getMyFeedback() {

        return essServiceInterface.getMyFeedback();
    }

    @GetMapping("/performance/development-plans")
    public List<DevelopmentPlanResponseDTO>
    getMyDevelopmentPlans() {

        return essServiceInterface
                .getMyDevelopmentPlans();
    }

    @GetMapping("/performance/performance-dashboard")
    public EmployeePerformanceDashboardResponseDTO
    getMyPerformanceDashboard() {

        return essServiceInterface
                .getMyPerformanceDashboard();
    }
}
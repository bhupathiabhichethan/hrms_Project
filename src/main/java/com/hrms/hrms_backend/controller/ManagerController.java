package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.service.interfaces.ManagerServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/manager")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('MANAGER','HR','ADMIN')")
public class ManagerController {

    private final ManagerServiceInterface managerServiceInterface;

    @GetMapping("/pending-leaves")
    public List<LeaveRequestResponseDTO> getPendingLeavesForMyTeam() {
        return managerServiceInterface.getPendingLeavesForMyTeam();
    }

    @PostMapping("/approve-leave/{leaveRequestId}")
    public LeaveRequestResponseDTO approveLeave(
            @PathVariable UUID leaveRequestId,
            @RequestBody ManagerLeaveReviewRequestDTO requestDTO
    ) {
        return managerServiceInterface.approveLeave(leaveRequestId, requestDTO);
    }

    @PostMapping("/reject-leave/{leaveRequestId}")
    public LeaveRequestResponseDTO rejectLeave(
            @PathVariable UUID leaveRequestId,
            @RequestBody ManagerLeaveReviewRequestDTO requestDTO
    ) {
        return managerServiceInterface.rejectLeave(leaveRequestId, requestDTO);
    }



    @GetMapping("/team-members")
    public List<EmployeeResponseDTO> getMyTeamMembers() {
        return managerServiceInterface.getMyTeamMembers();
    }

    @GetMapping("/team-attendance")
    public List<AttendanceResponseDTO> getTeamAttendance() {
        return managerServiceInterface.getTeamAttendance();
    }

    @GetMapping("/pending-regularizations")
    public List<AttendanceRegularizationResponseDTO>
    getPendingRegularizations() {
        return managerServiceInterface.getPendingRegularizations();
    }

    @PutMapping("/regularizations/{requestId}/approve")
    public AttendanceRegularizationResponseDTO
    approveRegularization(
            @PathVariable UUID requestId,
            @RequestBody AttendanceRegularizationReviewDTO dto
    ) {
        return managerServiceInterface
                .approveRegularization(requestId, dto);
    }

    @PutMapping("/regularizations/{requestId}/reject")
    public AttendanceRegularizationResponseDTO
    rejectRegularization(
            @PathVariable UUID requestId,
            @RequestBody AttendanceRegularizationReviewDTO dto
    ) {
        return managerServiceInterface
                .rejectRegularization(requestId, dto);
    }

    @GetMapping("/pending-separations")
    public List<SeparationResponseDTO>
    getPendingSeparationRequests() {

        return managerServiceInterface
                .getPendingSeparationRequests();
    }

    @PutMapping("/separations/{requestId}/approve")
    public SeparationResponseDTO approveSeparation(
            @PathVariable UUID requestId,
            @RequestBody SeparationReviewRequestDTO dto
    ) {

        return managerServiceInterface
                .approveSeparation(requestId, dto);
    }

    @PutMapping("/separations/{requestId}/reject")
    public SeparationResponseDTO rejectSeparation(
            @PathVariable UUID requestId,
            @RequestBody SeparationReviewRequestDTO dto
    ) {

        return managerServiceInterface
                .rejectSeparation(requestId, dto);
    }


    @GetMapping("/dashboard")
    public ManagerDashboardResponseDTO getManagerDashboard() {
        return managerServiceInterface.getManagerDashboard();
    }


    @GetMapping("/pending-goals")
    public List<GoalResponseDTO> getPendingGoals() {

        return managerServiceInterface.getPendingGoals();
    }

    @PutMapping("/goals/{goalId}/approve")
    public GoalResponseDTO approveGoal(
            @PathVariable UUID goalId,
            @RequestBody GoalStatusUpdateRequestDTO dto
    ) {

        return managerServiceInterface
                .approveGoal(goalId, dto);
    }

    @PutMapping("/goals/{goalId}/reject")
    public GoalResponseDTO rejectGoal(
            @PathVariable UUID goalId,
            @RequestBody GoalStatusUpdateRequestDTO dto
    ) {

        return managerServiceInterface
                .rejectGoal(goalId, dto);
    }

    @GetMapping("/team-goals")
    public List<GoalResponseDTO> getTeamGoals() {

        return managerServiceInterface.getTeamGoals();
    }

    @GetMapping("/team-goals/{employeeId}")
    public List<GoalResponseDTO> getEmployeeGoals(
            @PathVariable UUID employeeId
    ) {

        return managerServiceInterface
                .getEmployeeGoals(employeeId);
    }

    @GetMapping("/pending-performance-reviews")
    public List<PerformanceReviewResponseDTO>
    getPendingPerformanceReviews() {

        return managerServiceInterface
                .getPendingPerformanceReviews();
    }

    @PutMapping("/performance-reviews/{reviewId}/evaluate")
    public PerformanceReviewResponseDTO
    evaluatePerformanceReview(
            @PathVariable UUID reviewId,
            @RequestBody PerformanceReviewWorkflowRequestDTO dto
    ) {

        return managerServiceInterface
                .evaluatePerformanceReview(reviewId, dto);
    }

    @PutMapping("/performance-reviews/{reviewId}/finalize")
    public PerformanceReviewResponseDTO
    finalizePerformanceReview(
            @PathVariable UUID reviewId,
            @RequestBody PerformanceReviewWorkflowRequestDTO dto
    ) {

        return managerServiceInterface
                .finalizePerformanceReview(reviewId, dto);
    }

    @GetMapping("/team-performance-reviews")
    public List<PerformanceReviewResponseDTO>
    getTeamPerformanceReviews() {

        return managerServiceInterface
                .getTeamPerformanceReviews();
    }

    @GetMapping("/employee-performance-reviews/{employeeId}")
    public List<PerformanceReviewResponseDTO>
    getEmployeePerformanceReviews(
            @PathVariable UUID employeeId
    ) {

        return managerServiceInterface
                .getEmployeePerformanceReviews(employeeId);
    }

    @GetMapping("/team-development-plans")
    public List<DevelopmentPlanResponseDTO>
    getTeamDevelopmentPlans() {

        return managerServiceInterface
                .getTeamDevelopmentPlans();
    }

    @GetMapping("/employee-development-plans/{employeeId}")
    public List<DevelopmentPlanResponseDTO>
    getEmployeeDevelopmentPlans(
            @PathVariable UUID employeeId
    ) {

        return managerServiceInterface
                .getEmployeeDevelopmentPlans(employeeId);
    }



    @GetMapping("/team-assets")
    public List<AssetAssignmentResponseDTO> getTeamAssets() {

        return managerServiceInterface.getTeamAssets();
    }

    @GetMapping("/team-assets/{employeeId}")
    public List<AssetAssignmentResponseDTO> getEmployeeAssets(
            @PathVariable UUID employeeId
    ) {

        return managerServiceInterface.getEmployeeAssets(employeeId);
    }

    @GetMapping("/pending-asset-returns")
    public List<AssetReturnRequestResponseDTO>
    getPendingAssetReturnRequests() {

        return managerServiceInterface
                .getPendingAssetReturnRequests();
    }

    @PutMapping("/asset-returns/{requestId}/approve")
    public AssetReturnRequestResponseDTO
    approveAssetReturnRequest(
            @PathVariable UUID requestId,
            @RequestBody AssetReturnRequestApprovalDTO dto
    ) {

        return managerServiceInterface
                .approveAssetReturnRequest(requestId, dto);
    }

    @PutMapping("/asset-returns/{requestId}/reject")
    public AssetReturnRequestResponseDTO
    rejectAssetReturnRequest(
            @PathVariable UUID requestId,
            @RequestBody AssetReturnRequestApprovalDTO dto
    ) {

        return managerServiceInterface
                .rejectAssetReturnRequest(requestId, dto);
    }

    @GetMapping("/dashboard/by-date")
    public ManagerDashboardResponseDTO getManagerDashboardByDate(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {
        return managerServiceInterface.getManagerDashboardByDate(date);
    }
}
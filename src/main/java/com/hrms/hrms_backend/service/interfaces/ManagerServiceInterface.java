package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import com.hrms.hrms_backend.dto.request.AttendanceRegularizationReviewDTO;
import com.hrms.hrms_backend.dto.response.AttendanceRegularizationResponseDTO;
import com.hrms.hrms_backend.entity.AttendanceRegularization;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.repository.AttendanceRegularizationRepository;
import com.hrms.hrms_backend.service.interfaces.AttendanceServiceInterface;

public interface ManagerServiceInterface {

    List<EmployeeResponseDTO> getMyTeamMembers();

    List<LeaveRequestResponseDTO> getPendingLeavesForMyTeam();

    LeaveRequestResponseDTO approveLeave(UUID leaveRequestId, ManagerLeaveReviewRequestDTO requestDTO);

    LeaveRequestResponseDTO rejectLeave(UUID leaveRequestId, ManagerLeaveReviewRequestDTO requestDTO);

    List<AttendanceResponseDTO> getTeamAttendance();

    List<AttendanceRegularizationResponseDTO>
    getPendingRegularizations();

    AttendanceRegularizationResponseDTO
    approveRegularization(
            UUID requestId,
            AttendanceRegularizationReviewDTO dto
    );

    AttendanceRegularizationResponseDTO
    rejectRegularization(
            UUID requestId,
            AttendanceRegularizationReviewDTO dto
    );

    ManagerDashboardResponseDTO getManagerDashboard();

    ManagerDashboardResponseDTO getManagerDashboardByDate(LocalDate date);

    List<SeparationResponseDTO>
    getPendingSeparationRequests();

    SeparationResponseDTO
    approveSeparation(
            UUID requestId,
            SeparationReviewRequestDTO dto
    );

    List<GoalResponseDTO> getPendingGoals();

    GoalResponseDTO approveGoal(
            UUID goalId,
            GoalStatusUpdateRequestDTO dto
    );

    GoalResponseDTO rejectGoal(
            UUID goalId,
            GoalStatusUpdateRequestDTO dto
    );

    List<GoalResponseDTO> getTeamGoals();

    List<GoalResponseDTO> getEmployeeGoals(
            UUID employeeId
    );
    List<PerformanceReviewResponseDTO>
    getPendingPerformanceReviews();


    PerformanceReviewResponseDTO
    evaluatePerformanceReview(
            UUID reviewId,
            PerformanceReviewWorkflowRequestDTO dto
    );

    PerformanceReviewResponseDTO
    finalizePerformanceReview(
            UUID reviewId,
            PerformanceReviewWorkflowRequestDTO dto
    );

    List<PerformanceReviewResponseDTO>
    getTeamPerformanceReviews();

    List<PerformanceReviewResponseDTO>
    getEmployeePerformanceReviews(
            UUID employeeId
    );

    List<DevelopmentPlanResponseDTO>
    getTeamDevelopmentPlans();

    List<DevelopmentPlanResponseDTO>
    getEmployeeDevelopmentPlans(
            UUID employeeId
    );

    List<AssetAssignmentResponseDTO> getTeamAssets();

    List<AssetAssignmentResponseDTO> getEmployeeAssets(
            UUID employeeId
    );

    List<AssetReturnRequestResponseDTO> getPendingAssetReturnRequests();

    AssetReturnRequestResponseDTO approveAssetReturnRequest(
            UUID requestId,
            AssetReturnRequestApprovalDTO dto
    );

    AssetReturnRequestResponseDTO rejectAssetReturnRequest(
            UUID requestId,
            AssetReturnRequestApprovalDTO dto
    );

    SeparationResponseDTO
    rejectSeparation(
            UUID requestId,
            SeparationReviewRequestDTO dto
    );
}
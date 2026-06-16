package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;

import java.util.List;
import java.util.UUID;

public interface PerformanceServiceInterface {

    // REVIEW CYCLE

    List<ReviewCycleResponseDTO> createReviewCycles(
            List<ReviewCycleRequestDTO> requestDTOs
    );

    ReviewCycleResponseDTO getReviewCycleById(
            UUID reviewCycleId,
            UUID organizationId,
            UUID branchId
    );

    List<ReviewCycleResponseDTO> getAllReviewCycles(
            UUID organizationId,
            UUID branchId
    );

    // GOAL

    List<GoalResponseDTO> createGoals(
            List<GoalRequestDTO> requestDTOs
    );

    GoalResponseDTO getGoalById(
            UUID goalId,
            UUID organizationId,
            UUID branchId
    );

    List<GoalResponseDTO> getAllGoals(
            UUID organizationId,
            UUID branchId
    );

    List<GoalResponseDTO> getGoalsByEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    // PERFORMANCE REVIEW

    List<PerformanceReviewResponseDTO> createPerformanceReviews(
            List<PerformanceReviewRequestDTO> requestDTOs
    );

    PerformanceReviewResponseDTO getPerformanceReviewById(
            UUID reviewId,
            UUID organizationId,
            UUID branchId
    );

    List<PerformanceReviewResponseDTO> getAllPerformanceReviews(
            UUID organizationId,
            UUID branchId
    );

    List<PerformanceReviewResponseDTO> getReviewsByEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    // FEEDBACK

    List<FeedbackResponseDTO> createFeedbacks(
            List<FeedbackRequestDTO> requestDTOs
    );

    FeedbackResponseDTO getFeedbackById(
            UUID feedbackId,
            UUID organizationId,
            UUID branchId
    );

    List<FeedbackResponseDTO> getAllFeedbacks(
            UUID organizationId,
            UUID branchId
    );

    List<FeedbackResponseDTO> getFeedbacksByEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    // DEVELOPMENT PLAN

    List<DevelopmentPlanResponseDTO> createDevelopmentPlans(
            List<DevelopmentPlanRequestDTO> requestDTOs
    );

    DevelopmentPlanResponseDTO getDevelopmentPlanById(
            UUID developmentPlanId,
            UUID organizationId,
            UUID branchId
    );

    List<DevelopmentPlanResponseDTO> getAllDevelopmentPlans(
            UUID organizationId,
            UUID branchId
    );

    List<DevelopmentPlanResponseDTO> getDevelopmentPlansByEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );


    GoalResponseDTO updateGoalProgress(
            UUID goalId,
            UUID organizationId,
            UUID branchId,
            GoalProgressUpdateRequestDTO requestDTO
    );

    GoalResponseDTO submitGoal(
            UUID goalId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    );

    GoalResponseDTO approveGoal(
            UUID goalId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    );

    GoalResponseDTO rejectGoal(
            UUID goalId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    );

    GoalResponseDTO cancelGoal(
            UUID goalId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    );


    ReviewCycleResponseDTO activateReviewCycle(
            UUID reviewCycleId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    );

    ReviewCycleResponseDTO startReviewPhase(
            UUID reviewCycleId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    );

    ReviewCycleResponseDTO closeReviewCycle(
            UUID reviewCycleId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    );

    ReviewCycleResponseDTO archiveReviewCycle(
            UUID reviewCycleId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    );

    PerformanceReviewResponseDTO submitSelfReview(
            UUID reviewId,
            UUID organizationId,
            UUID branchId,
            PerformanceReviewWorkflowRequestDTO requestDTO
    );

    PerformanceReviewResponseDTO managerEvaluateReview(
            UUID reviewId,
            UUID organizationId,
            UUID branchId,
            PerformanceReviewWorkflowRequestDTO requestDTO
    );

    PerformanceReviewResponseDTO finalizeReview(
            UUID reviewId,
            UUID organizationId,
            UUID branchId,
            PerformanceReviewWorkflowRequestDTO requestDTO
    );

    PerformanceReviewResponseDTO rejectReview(
            UUID reviewId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    );


    DevelopmentPlanResponseDTO startDevelopmentPlan(
            UUID planId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    );

    DevelopmentPlanResponseDTO submitDevelopmentPlanReview(
            UUID planId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    );

    DevelopmentPlanResponseDTO completeDevelopmentPlan(
            UUID planId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    );

    DevelopmentPlanResponseDTO cancelDevelopmentPlan(
            UUID planId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    );

    PerformanceDashboardResponseDTO getPerformanceDashboard(
            UUID organizationId,
            UUID branchId
    );
}
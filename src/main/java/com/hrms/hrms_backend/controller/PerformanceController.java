package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.service.interfaces.PerformanceServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/performance")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
public class PerformanceController {

    private final PerformanceServiceInterface performanceService;

    // REVIEW CYCLE

    @PostMapping("/review-cycles")
    public List<ReviewCycleResponseDTO> createReviewCycles(
            @RequestBody List<ReviewCycleRequestDTO> requestDTOs
    ) {
        return performanceService.createReviewCycles(requestDTOs);
    }

    @GetMapping("/review-cycles/{reviewCycleId}")
    public ReviewCycleResponseDTO getReviewCycleById(
            @PathVariable UUID reviewCycleId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return performanceService.getReviewCycleById(
                reviewCycleId,
                organizationId,
                branchId
        );
    }

    @GetMapping("/review-cycles")
    public List<ReviewCycleResponseDTO> getAllReviewCycles(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return performanceService.getAllReviewCycles(
                organizationId,
                branchId
        );
    }

    // GOAL

    @PostMapping("/goals")
    public List<GoalResponseDTO> createGoals(
            @RequestBody List<GoalRequestDTO> requestDTOs
    ) {
        return performanceService.createGoals(requestDTOs);
    }

    @GetMapping("/goals/{goalId}")
    public GoalResponseDTO getGoalById(
            @PathVariable UUID goalId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return performanceService.getGoalById(
                goalId,
                organizationId,
                branchId
        );
    }

    @GetMapping("/goals")
    public List<GoalResponseDTO> getAllGoals(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return performanceService.getAllGoals(
                organizationId,
                branchId
        );
    }

    @GetMapping("/employees/{employeeId}/goals")
    public List<GoalResponseDTO> getGoalsByEmployee(
            @PathVariable UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return performanceService.getGoalsByEmployee(
                employeeId,
                organizationId,
                branchId
        );
    }

    // PERFORMANCE REVIEW

    @PostMapping("/reviews")
    public List<PerformanceReviewResponseDTO> createPerformanceReviews(
            @RequestBody List<PerformanceReviewRequestDTO> requestDTOs
    ) {
        return performanceService.createPerformanceReviews(requestDTOs);
    }

    @GetMapping("/reviews/{reviewId}")
    public PerformanceReviewResponseDTO getPerformanceReviewById(
            @PathVariable UUID reviewId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return performanceService.getPerformanceReviewById(
                reviewId,
                organizationId,
                branchId
        );
    }

    @GetMapping("/reviews")
    public List<PerformanceReviewResponseDTO> getAllPerformanceReviews(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return performanceService.getAllPerformanceReviews(
                organizationId,
                branchId
        );
    }

    @GetMapping("/employees/{employeeId}/reviews")
    public List<PerformanceReviewResponseDTO> getReviewsByEmployee(
            @PathVariable UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return performanceService.getReviewsByEmployee(
                employeeId,
                organizationId,
                branchId
        );
    }

    // FEEDBACK

    @PostMapping("/feedbacks")
    public List<FeedbackResponseDTO> createFeedbacks(
            @RequestBody List<FeedbackRequestDTO> requestDTOs
    ) {
        return performanceService.createFeedbacks(requestDTOs);
    }

    @GetMapping("/feedbacks/{feedbackId}")
    public FeedbackResponseDTO getFeedbackById(
            @PathVariable UUID feedbackId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return performanceService.getFeedbackById(
                feedbackId,
                organizationId,
                branchId
        );
    }

    @GetMapping("/feedbacks")
    public List<FeedbackResponseDTO> getAllFeedbacks(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return performanceService.getAllFeedbacks(
                organizationId,
                branchId
        );
    }

    @GetMapping("/employees/{employeeId}/feedbacks")
    public List<FeedbackResponseDTO> getFeedbacksByEmployee(
            @PathVariable UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return performanceService.getFeedbacksByEmployee(
                employeeId,
                organizationId,
                branchId
        );
    }

    // DEVELOPMENT PLAN

    @PostMapping("/development-plans")
    public List<DevelopmentPlanResponseDTO> createDevelopmentPlans(
            @RequestBody List<DevelopmentPlanRequestDTO> requestDTOs
    ) {
        return performanceService.createDevelopmentPlans(requestDTOs);
    }

    @GetMapping("/development-plans/{developmentPlanId}")
    public DevelopmentPlanResponseDTO getDevelopmentPlanById(
            @PathVariable UUID developmentPlanId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return performanceService.getDevelopmentPlanById(
                developmentPlanId,
                organizationId,
                branchId
        );
    }

    @GetMapping("/development-plans")
    public List<DevelopmentPlanResponseDTO> getAllDevelopmentPlans(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return performanceService.getAllDevelopmentPlans(
                organizationId,
                branchId
        );
    }

    @GetMapping("/employees/{employeeId}/development-plans")
    public List<DevelopmentPlanResponseDTO> getDevelopmentPlansByEmployee(
            @PathVariable UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return performanceService.getDevelopmentPlansByEmployee(
                employeeId,
                organizationId,
                branchId
        );
    }

    @PutMapping("/goals/{goalId}/progress")
    public GoalResponseDTO updateGoalProgress(
            @PathVariable UUID goalId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody GoalProgressUpdateRequestDTO requestDTO
    ) {
        return performanceService.updateGoalProgress(
                goalId,
                organizationId,
                branchId,
                requestDTO
        );
    }



    @PutMapping("/goals/{goalId}/submit")
    public GoalResponseDTO submitGoal(
            @PathVariable UUID goalId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody GoalStatusUpdateRequestDTO requestDTO
    ) {
        return performanceService.submitGoal(
                goalId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @PutMapping("/goals/{goalId}/approve")
    public GoalResponseDTO approveGoal(
            @PathVariable UUID goalId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody GoalStatusUpdateRequestDTO requestDTO
    ) {
        return performanceService.approveGoal(
                goalId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @PutMapping("/goals/{goalId}/reject")
    public GoalResponseDTO rejectGoal(
            @PathVariable UUID goalId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody GoalStatusUpdateRequestDTO requestDTO
    ) {
        return performanceService.rejectGoal(
                goalId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @PutMapping("/goals/{goalId}/cancel")
    public GoalResponseDTO cancelGoal(
            @PathVariable UUID goalId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody GoalStatusUpdateRequestDTO requestDTO
    ) {
        return performanceService.cancelGoal(
                goalId,
                organizationId,
                branchId,
                requestDTO
        );
    }


    @PutMapping("/review-cycles/{reviewCycleId}/activate")
    public ReviewCycleResponseDTO activateReviewCycle(
            @PathVariable UUID reviewCycleId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody GoalStatusUpdateRequestDTO requestDTO
    ) {
        return performanceService.activateReviewCycle(
                reviewCycleId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @PutMapping("/review-cycles/{reviewCycleId}/start-review")
    public ReviewCycleResponseDTO startReviewPhase(
            @PathVariable UUID reviewCycleId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody GoalStatusUpdateRequestDTO requestDTO
    ) {
        return performanceService.startReviewPhase(
                reviewCycleId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @PutMapping("/review-cycles/{reviewCycleId}/close")
    public ReviewCycleResponseDTO closeReviewCycle(
            @PathVariable UUID reviewCycleId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody GoalStatusUpdateRequestDTO requestDTO
    ) {
        return performanceService.closeReviewCycle(
                reviewCycleId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @PutMapping("/review-cycles/{reviewCycleId}/archive")
    public ReviewCycleResponseDTO archiveReviewCycle(
            @PathVariable UUID reviewCycleId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody GoalStatusUpdateRequestDTO requestDTO
    ) {
        return performanceService.archiveReviewCycle(
                reviewCycleId,
                organizationId,
                branchId,
                requestDTO
        );
    }


    @PutMapping("/performance-reviews/{reviewId}/submit-self-review")
    public PerformanceReviewResponseDTO submitSelfReview(
            @PathVariable UUID reviewId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody PerformanceReviewWorkflowRequestDTO requestDTO
    ) {
        return performanceService.submitSelfReview(
                reviewId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @PutMapping("/performance-reviews/{reviewId}/manager-evaluate")
    public PerformanceReviewResponseDTO managerEvaluateReview(
            @PathVariable UUID reviewId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody PerformanceReviewWorkflowRequestDTO requestDTO
    ) {
        return performanceService.managerEvaluateReview(
                reviewId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @PutMapping("/performance-reviews/{reviewId}/finalize")
    public PerformanceReviewResponseDTO finalizeReview(
            @PathVariable UUID reviewId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody PerformanceReviewWorkflowRequestDTO requestDTO
    ) {
        return performanceService.finalizeReview(
                reviewId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @PutMapping("/performance-reviews/{reviewId}/reject")
    public PerformanceReviewResponseDTO rejectReview(
            @PathVariable UUID reviewId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody GoalStatusUpdateRequestDTO requestDTO
    ) {
        return performanceService.rejectReview(
                reviewId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @PutMapping("/development-plans/{planId}/start")
    public DevelopmentPlanResponseDTO startDevelopmentPlan(
            @PathVariable UUID planId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody GoalStatusUpdateRequestDTO requestDTO
    ) {
        return performanceService.startDevelopmentPlan(
                planId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @PutMapping("/development-plans/{planId}/submit-review")
    public DevelopmentPlanResponseDTO submitDevelopmentPlanReview(
            @PathVariable UUID planId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody GoalStatusUpdateRequestDTO requestDTO
    ) {
        return performanceService.submitDevelopmentPlanReview(
                planId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @PutMapping("/development-plans/{planId}/complete")
    public DevelopmentPlanResponseDTO completeDevelopmentPlan(
            @PathVariable UUID planId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody GoalStatusUpdateRequestDTO requestDTO
    ) {
        return performanceService.completeDevelopmentPlan(
                planId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @PutMapping("/development-plans/{planId}/cancel")
    public DevelopmentPlanResponseDTO cancelDevelopmentPlan(
            @PathVariable UUID planId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody GoalStatusUpdateRequestDTO requestDTO
    ) {
        return performanceService.cancelDevelopmentPlan(
                planId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @GetMapping("/dashboard")
    public PerformanceDashboardResponseDTO getDashboard(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return performanceService.getPerformanceDashboard(
                organizationId,
                branchId
        );
    }
}
package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.entity.*;

public class PerformanceMapper {

    // ================= REVIEW CYCLE =================

    public static ReviewCycle toReviewCycleEntity(ReviewCycleRequestDTO dto) {
        return ReviewCycle.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .cycleName(dto.getCycleName())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .status(dto.getStatus())
//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static ReviewCycleResponseDTO toReviewCycleResponse(ReviewCycle reviewCycle) {
        return ReviewCycleResponseDTO.builder()
                .referenceId(reviewCycle.getReferenceId())
                .organizationId(reviewCycle.getOrganizationId())
                .branchId(reviewCycle.getBranchId())
                .cycleName(reviewCycle.getCycleName())
                .startDate(reviewCycle.getStartDate())
                .endDate(reviewCycle.getEndDate())
                .status(reviewCycle.getStatus())
                .createdAt(reviewCycle.getCreatedAt())
                .modifiedAt(reviewCycle.getModifiedAt())

                .createdBy(reviewCycle.getCreatedBy())
                .modifiedBy(reviewCycle.getModifiedBy())
                .build();
    }

    // ================= GOAL =================

    // ================= GOAL =================

    public static Goal toGoalEntity(GoalRequestDTO dto) {

        return Goal.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .employeeId(dto.getEmployeeId())
                .reviewCycleId(dto.getReviewCycleId())
                .goalType(dto.getGoalType())
                .title(dto.getTitle())
                .description(dto.getDescription())
                .targetValue(dto.getTargetValue())
                .achievedValue(dto.getAchievedValue())
                .weight(dto.getWeight())
                .dueDate(dto.getDueDate())
                .status(
                        dto.getStatus() != null
                                ? Goal.GoalStatus.valueOf(dto.getStatus())
                                : null
                )
                .completionPercent(dto.getCompletionPercent())
//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static GoalResponseDTO toGoalResponse(
            Goal goal,
            Employee employee,
            ReviewCycle reviewCycle
    ) {

        return GoalResponseDTO.builder()
                .referenceId(goal.getReferenceId())
                .organizationId(goal.getOrganizationId())
                .branchId(goal.getBranchId())
                .employeeId(goal.getEmployeeId())
                .employeeName(employee != null ? getEmployeeFullName(employee) : null)
                .reviewCycleId(goal.getReviewCycleId())
                .reviewCycleName(reviewCycle != null ? reviewCycle.getCycleName() : null)
                .goalType(goal.getGoalType())
                .title(goal.getTitle())
                .description(goal.getDescription())
                .targetValue(goal.getTargetValue())
                .achievedValue(goal.getAchievedValue())
                .weight(goal.getWeight())
                .dueDate(goal.getDueDate())
                .status(String.valueOf(goal.getStatus()))
                .completionPercent(goal.getCompletionPercent())
                .createdAt(goal.getCreatedAt())
                .modifiedAt(goal.getModifiedAt())

                .createdBy(goal.getCreatedBy())
                .modifiedBy(goal.getModifiedBy())
                .build();
    }

    // ================= PERFORMANCE REVIEW =================

    public static PerformanceReview toPerformanceReviewEntity(
            PerformanceReviewRequestDTO dto
    ) {

        return PerformanceReview.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .employeeId(dto.getEmployeeId())
                .reviewCycleId(dto.getReviewCycleId())
                .reviewerEmployeeId(dto.getReviewerEmployeeId())

                .selfRating(dto.getSelfRating())
                .managerRating(dto.getManagerRating())
                .finalRating(dto.getFinalRating())

                .strengths(dto.getStrengths())
                .areasOfImprovement(dto.getAreasOfImprovement())
                .reviewComments(dto.getReviewComments())
                .reviewStatus(dto.getReviewStatus())

//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static PerformanceReviewResponseDTO toPerformanceReviewResponse(
            PerformanceReview review,
            Employee employee,
            Employee reviewer,
            ReviewCycle reviewCycle
    ) {
        return PerformanceReviewResponseDTO.builder()
                .referenceId(review.getReferenceId())
                .organizationId(review.getOrganizationId())
                .branchId(review.getBranchId())
                .employeeId(review.getEmployeeId())
                .employeeName(employee != null ? getEmployeeFullName(employee) : null)
                .reviewCycleId(review.getReviewCycleId())
                .reviewCycleName(reviewCycle != null ? reviewCycle.getCycleName() : null)
                .reviewerEmployeeId(review.getReviewerEmployeeId())
                .reviewerEmployeeName(reviewer != null ? getEmployeeFullName(reviewer) : null)

                .selfRating(review.getSelfRating())
                .managerRating(review.getManagerRating())
                .finalRating(review.getFinalRating())

                .ratingBand(review.getRatingBand())
                .goalKpiScore(review.getGoalKpiScore())

                .strengths(review.getStrengths())
                .areasOfImprovement(review.getAreasOfImprovement())
                .reviewComments(review.getReviewComments())
                .reviewStatus(review.getReviewStatus())

                .createdAt(review.getCreatedAt())
                .modifiedAt(review.getModifiedAt())

                .createdBy(review.getCreatedBy())
                .modifiedBy(review.getModifiedBy())
                .build();
    }

    // ================= FEEDBACK =================

    public static Feedback toFeedbackEntity(FeedbackRequestDTO dto) {
        return Feedback.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .employeeId(dto.getEmployeeId())
                .givenByEmployeeId(dto.getGivenByEmployeeId())
                .feedbackText(dto.getFeedbackText())
                .feedbackType(dto.getFeedbackType())
//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static FeedbackResponseDTO toFeedbackResponse(
            Feedback feedback,
            Employee employee,
            Employee givenByEmployee
    ) {
        return FeedbackResponseDTO.builder()
                .referenceId(feedback.getReferenceId())
                .organizationId(feedback.getOrganizationId())
                .branchId(feedback.getBranchId())
                .employeeId(feedback.getEmployeeId())
                .employeeName(employee != null ? getEmployeeFullName(employee) : null)
                .givenByEmployeeId(feedback.getGivenByEmployeeId())
                .givenByEmployeeName(
                        givenByEmployee != null ? getEmployeeFullName(givenByEmployee) : null
                )
                .feedbackText(feedback.getFeedbackText())
                .feedbackType(feedback.getFeedbackType())
                .createdAt(feedback.getCreatedAt())
                .modifiedAt(feedback.getModifiedAt())

                .createdBy(feedback.getCreatedBy())
                .modifiedBy(feedback.getModifiedBy())
                .build();
    }

    // ================= DEVELOPMENT PLAN =================

    public static DevelopmentPlan toDevelopmentPlanEntity(
            DevelopmentPlanRequestDTO dto
    ) {
        return DevelopmentPlan.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .employeeId(dto.getEmployeeId())
                .planTitle(dto.getPlanTitle())
                .planDescription(dto.getPlanDescription())
                .targetCompletionDate(dto.getTargetCompletionDate())
                .planStatus(dto.getPlanStatus())
//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static DevelopmentPlanResponseDTO toDevelopmentPlanResponse(
            DevelopmentPlan plan,
            Employee employee
    ) {
        return DevelopmentPlanResponseDTO.builder()
                .referenceId(plan.getReferenceId())
                .organizationId(plan.getOrganizationId())
                .branchId(plan.getBranchId())
                .employeeId(plan.getEmployeeId())
                .employeeName(employee != null ? getEmployeeFullName(employee) : null)
                .planTitle(plan.getPlanTitle())
                .planDescription(plan.getPlanDescription())
                .targetCompletionDate(plan.getTargetCompletionDate())
                .planStatus(plan.getPlanStatus())
                .createdAt(plan.getCreatedAt())
                .modifiedAt(plan.getModifiedAt())

                .createdBy(plan.getCreatedBy())
                .modifiedBy(plan.getModifiedBy())
                .build();
    }

    private static String getEmployeeFullName(Employee employee) {
        if (employee == null) {
            return null;
        }

        return employee.getLastName() == null
                ? employee.getFirstName()
                : employee.getFirstName() + " " + employee.getLastName();
    }
}
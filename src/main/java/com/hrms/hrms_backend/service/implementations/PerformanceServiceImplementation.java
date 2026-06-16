package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.entity.*;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.PerformanceMapper;
import com.hrms.hrms_backend.repository.*;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;
import com.hrms.hrms_backend.service.interfaces.EmailServiceInterface;
import com.hrms.hrms_backend.service.interfaces.PerformanceServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import com.hrms.hrms_backend.service.interfaces.AuditLogServiceInterface;

@Service
@RequiredArgsConstructor
public class PerformanceServiceImplementation
        implements PerformanceServiceInterface {

    private final ReviewCycleRepository reviewCycleRepository;
    private final GoalRepository goalRepository;
    private final PerformanceReviewRepository performanceReviewRepository;
    private final FeedbackRepository feedbackRepository;
    private final DevelopmentPlanRepository developmentPlanRepository;
    private final EmployeeRepository employeeRepository;
    private final EmailServiceInterface emailServiceInterface;
    private final CurrentUserServiceInterface currentUserServiceInterface;
    private final AuditLogServiceInterface auditLogServiceInterface;

    private Boolean promotionRecommended;

    private Boolean incrementRecommended;

    private BigDecimal recommendedIncrementPercent;

    // =========================================================
    // REVIEW CYCLE
    // =========================================================
    @Override
    public List<ReviewCycleResponseDTO> createReviewCycles(
            List<ReviewCycleRequestDTO> requestDTOs
    ) {

        return requestDTOs.stream()
                .map(dto -> {

                    reviewCycleRepository
                            .findByCycleNameAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    dto.getCycleName(),
                                    dto.getOrganizationId(),
                                    dto.getBranchId()
                            )
                            .ifPresent(cycle -> {
                                throw new IllegalStateException(
                                        "Review cycle already exists"
                                );
                            });

                    if (dto.getStartDate().isAfter(dto.getEndDate())) {

                        throw new InvalidRequestException(
                                "Review cycle start date cannot be after end date"
                        );
                    }

                    UUID currentUserId =
                            currentUserServiceInterface.getCurrentUserId();

                    ReviewCycle reviewCycle =
                            PerformanceMapper.toReviewCycleEntity(dto);

                    reviewCycle.setCreatedBy(currentUserId);

                    reviewCycle.setCreatedAt(LocalDateTime.now());

                    ReviewCycle savedCycle =
                            reviewCycleRepository.save(reviewCycle);

                    createAuditLog(
                            savedCycle.getOrganizationId(),
                            savedCycle.getBranchId(),
                            "CREATE",
                            "REVIEW_CYCLE",
                            savedCycle.getReferenceId(),
                            null,
                            Map.of(
                                    "cycleName", savedCycle.getCycleName(),
                                    "status", savedCycle.getStatus()
                            )
                    );

                    return PerformanceMapper.toReviewCycleResponse(savedCycle);

                })
                .toList();
    }

    @Override
    public ReviewCycleResponseDTO getReviewCycleById(
            UUID reviewCycleId,
            UUID organizationId,
            UUID branchId
    ) {

        ReviewCycle reviewCycle = getReviewCycle(
                reviewCycleId,
                organizationId,
                branchId
        );

        return buildReviewCycleResponse(reviewCycle);
    }

    @Override
    public List<ReviewCycleResponseDTO> getAllReviewCycles(
            UUID organizationId,
            UUID branchId
    ) {

        return reviewCycleRepository
                .findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildReviewCycleResponse)
                .toList();
    }

    // =========================================================
    // GOAL
    // =========================================================

    @Override
    public List<GoalResponseDTO> createGoals(
            List<GoalRequestDTO> requestDTOs
    ) {

        return requestDTOs.stream()
                .map(this::createSingleGoal)
                .toList();
    }

    @Override
    public GoalResponseDTO getGoalById(
            UUID goalId,
            UUID organizationId,
            UUID branchId
    ) {

        Goal goal = getGoal(
                goalId,
                organizationId,
                branchId
        );

        return buildGoalResponse(goal);
    }

    @Override
    public List<GoalResponseDTO> getAllGoals(
            UUID organizationId,
            UUID branchId
    ) {

        return goalRepository
                .findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildGoalResponse)
                .toList();
    }

    @Override
    public List<GoalResponseDTO> getGoalsByEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        getActiveEmployee(
                employeeId,
                organizationId,
                branchId
        );

        return goalRepository
                .findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildGoalResponse)
                .toList();
    }

    // =========================================================
    // GOAL PROGRESS
    // =========================================================

    @Override
    public GoalResponseDTO updateGoalProgress(
            UUID goalId,
            UUID organizationId,
            UUID branchId,
            GoalProgressUpdateRequestDTO requestDTO
    ) {

        Goal goal = getGoal(
                goalId,
                organizationId,
                branchId
        );

        if (
                goal.getStatus() != Goal.GoalStatus.APPROVED
                        && goal.getStatus() != Goal.GoalStatus.IN_PROGRESS
        ) {

            throw new IllegalStateException(
                    "Progress can be updated only for approved goals"
            );
        }

        BigDecimal achievedValue =
                requestDTO.getAchievedValue();

        if (achievedValue == null) {

            throw new IllegalArgumentException(
                    "Achieved value is required"
            );
        }

        if (
                goal.getTargetValue() == null
                        || goal.getTargetValue()
                        .compareTo(BigDecimal.ZERO) <= 0
        ) {

            throw new IllegalStateException(
                    "Target value must be greater than zero"
            );
        }

        if (achievedValue.compareTo(BigDecimal.ZERO) < 0) {

            throw new InvalidRequestException(
                    "Achieved value cannot be negative"
            );
        }

        goal.setAchievedValue(achievedValue);

        BigDecimal completionPercent =
                achievedValue
                        .multiply(BigDecimal.valueOf(100))
                        .divide(
                                goal.getTargetValue(),
                                2,
                                java.math.RoundingMode.HALF_UP
                        );

        if (
                completionPercent.compareTo(
                        BigDecimal.valueOf(100)
                ) > 0
        ) {

            completionPercent =
                    BigDecimal.valueOf(100);
        }

        goal.setCompletionPercent(
                completionPercent
        );

        if (
                completionPercent.compareTo(
                        BigDecimal.valueOf(100)
                ) >= 0
        ) {

            goal.setStatus(
                    Goal.GoalStatus.COMPLETED
            );

        } else {

            goal.setStatus(
                    Goal.GoalStatus.IN_PROGRESS
            );
        }

        goal.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        Goal savedGoal =
                goalRepository.save(goal);

        createAuditLog(
                savedGoal.getOrganizationId(),
                savedGoal.getBranchId(),
                "UPDATE_PROGRESS",
                "GOAL",
                savedGoal.getReferenceId(),
                null,
                Map.of(
                        "completionPercent",
                        savedGoal.getCompletionPercent()
                )
        );

        return buildGoalResponse(savedGoal);
    }

    // =========================================================
    // GOAL WORKFLOW
    // =========================================================

    @Override
    public GoalResponseDTO submitGoal(
            UUID goalId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    ) {

        Goal goal = getGoal(
                goalId,
                organizationId,
                branchId
        );

        if (
                goal.getStatus()
                        != Goal.GoalStatus.DRAFT
        ) {

            throw new IllegalStateException(
                    "Only draft goals can be submitted"
            );
        }

        goal.setStatus(Goal.GoalStatus.SUBMITTED);
        goal.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        Goal savedGoal = goalRepository.save(goal);

        return buildGoalResponse(savedGoal);
    }

    @Override
    public GoalResponseDTO approveGoal(
            UUID goalId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    ) {

        Goal goal = getGoal(
                goalId,
                organizationId,
                branchId
        );

        if (
                goal.getStatus()
                        != Goal.GoalStatus.SUBMITTED
        ) {

            throw new IllegalStateException(
                    "Only submitted goals can be approved"
            );
        }

        goal.setStatus(Goal.GoalStatus.APPROVED);
        goal.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        Goal savedGoal = goalRepository.save(goal);
        createAuditLog(
                savedGoal.getOrganizationId(),
                savedGoal.getBranchId(),
                "APPROVE",
                "GOAL",
                savedGoal.getReferenceId(),
                Map.of("status", "SUBMITTED"),
                Map.of("status", "APPROVED")
        );

        return buildGoalResponse(savedGoal);
    }

    @Override
    public GoalResponseDTO rejectGoal(
            UUID goalId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    ) {

        Goal goal = getGoal(
                goalId,
                organizationId,
                branchId
        );

        if (
                goal.getStatus()
                        != Goal.GoalStatus.SUBMITTED
        ) {

            throw new IllegalStateException(
                    "Only submitted goals can be rejected"
            );
        }

        goal.setStatus(Goal.GoalStatus.REJECTED);
        goal.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        Goal savedGoal = goalRepository.save(goal);
        createAuditLog(
                savedGoal.getOrganizationId(),
                savedGoal.getBranchId(),
                "REJECT",
                "GOAL",
                savedGoal.getReferenceId(),
                Map.of("status", "SUBMITTED"),
                Map.of("status", "REJECTED")
        );

        return buildGoalResponse(savedGoal);
    }

    @Override
    public GoalResponseDTO cancelGoal(
            UUID goalId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    ) {

        Goal goal = getGoal(
                goalId,
                organizationId,
                branchId
        );

        if (
                goal.getStatus()
                        == Goal.GoalStatus.COMPLETED
        ) {

            throw new IllegalStateException(
                    "Completed goals cannot be cancelled"
            );
        }

        goal.setStatus(Goal.GoalStatus.CANCELLED);
        goal.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        Goal savedGoal = goalRepository.save(goal);

        return buildGoalResponse(savedGoal);
    }

    // =========================================================
    // REVIEW CYCLE WORKFLOW
    // =========================================================

    @Override
    public ReviewCycleResponseDTO activateReviewCycle(
            UUID reviewCycleId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    ) {

        ReviewCycle cycle = getReviewCycle(
                reviewCycleId,
                organizationId,
                branchId
        );

        if (
                cycle.getStatus()
                        != ReviewCycle.ReviewCycleStatus.PLANNED
        ) {

            throw new IllegalStateException(
                    "Only planned cycles can be activated"
            );
        }

        cycle.setStatus(
                ReviewCycle.ReviewCycleStatus.ACTIVE
        );

        cycle.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        ReviewCycle savedCycle =
                reviewCycleRepository.save(cycle);

        return buildReviewCycleResponse(savedCycle);
    }

    @Override
    public ReviewCycleResponseDTO startReviewPhase(
            UUID reviewCycleId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    ) {

        ReviewCycle cycle = getReviewCycle(
                reviewCycleId,
                organizationId,
                branchId
        );

        if (
                cycle.getStatus()
                        != ReviewCycle.ReviewCycleStatus.ACTIVE
        ) {

            throw new IllegalStateException(
                    "Only active cycles can start review phase"
            );
        }

        cycle.setStatus(
                ReviewCycle.ReviewCycleStatus.REVIEW_IN_PROGRESS
        );

        cycle.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        ReviewCycle savedCycle =
                reviewCycleRepository.save(cycle);

        return buildReviewCycleResponse(savedCycle);
    }

    @Override
    public ReviewCycleResponseDTO closeReviewCycle(
            UUID reviewCycleId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    ) {

        ReviewCycle cycle = getReviewCycle(
                reviewCycleId,
                organizationId,
                branchId
        );

        if (
                cycle.getStatus()
                        != ReviewCycle.ReviewCycleStatus.REVIEW_IN_PROGRESS
        ) {

            throw new IllegalStateException(
                    "Only review-in-progress cycles can be closed"
            );
        }

        cycle.setStatus(
                ReviewCycle.ReviewCycleStatus.CLOSED
        );

        cycle.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        ReviewCycle savedCycle =
                reviewCycleRepository.save(cycle);

        return buildReviewCycleResponse(savedCycle);
    }

    @Override
    public ReviewCycleResponseDTO archiveReviewCycle(
            UUID reviewCycleId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    ) {

        ReviewCycle cycle = getReviewCycle(
                reviewCycleId,
                organizationId,
                branchId
        );

        if (
                cycle.getStatus()
                        != ReviewCycle.ReviewCycleStatus.CLOSED
        ) {

            throw new IllegalStateException(
                    "Only closed cycles can be archived"
            );
        }

        cycle.setStatus(
                ReviewCycle.ReviewCycleStatus.ARCHIVED
        );

        cycle.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        ReviewCycle savedCycle =
                reviewCycleRepository.save(cycle);

        return buildReviewCycleResponse(savedCycle);
    }

    // =========================================================
    // PERFORMANCE REVIEW
    // =========================================================

    @Override
    public List<PerformanceReviewResponseDTO> createPerformanceReviews(
            List<PerformanceReviewRequestDTO> requestDTOs
    ) {

        return requestDTOs.stream()
                .map(this::createSinglePerformanceReview)
                .toList();
    }

    @Override
    public PerformanceReviewResponseDTO getPerformanceReviewById(
            UUID reviewId,
            UUID organizationId,
            UUID branchId
    ) {

        PerformanceReview review =
                performanceReviewRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                reviewId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Performance review not found"
                                ));

        return buildPerformanceReviewResponse(review);
    }

    @Override
    public List<PerformanceReviewResponseDTO> getAllPerformanceReviews(
            UUID organizationId,
            UUID branchId
    ) {

        return performanceReviewRepository
                .findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildPerformanceReviewResponse)
                .toList();
    }

    @Override
    public List<PerformanceReviewResponseDTO> getReviewsByEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        getActiveEmployee(
                employeeId,
                organizationId,
                branchId
        );

        return performanceReviewRepository
                .findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildPerformanceReviewResponse)
                .toList();
    }

    // =========================================================
    // FEEDBACK
    // =========================================================

    @Override
    public List<FeedbackResponseDTO> createFeedbacks(
            List<FeedbackRequestDTO> requestDTOs
    ) {

        return requestDTOs.stream()
                .map(this::createSingleFeedback)
                .toList();
    }

    @Override
    public FeedbackResponseDTO getFeedbackById(
            UUID feedbackId,
            UUID organizationId,
            UUID branchId
    ) {

        Feedback feedback = feedbackRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        feedbackId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Feedback not found"
                        ));

        return buildFeedbackResponse(feedback);
    }

    @Override
    public List<FeedbackResponseDTO> getAllFeedbacks(
            UUID organizationId,
            UUID branchId
    ) {

        return feedbackRepository
                .findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildFeedbackResponse)
                .toList();
    }

    @Override
    public List<FeedbackResponseDTO> getFeedbacksByEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        getActiveEmployee(
                employeeId,
                organizationId,
                branchId
        );

        return feedbackRepository
                .findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildFeedbackResponse)
                .toList();
    }

    // =========================================================
    // DEVELOPMENT PLAN
    // =========================================================

    @Override
    public List<DevelopmentPlanResponseDTO> createDevelopmentPlans(
            List<DevelopmentPlanRequestDTO> requestDTOs
    ) {

        return requestDTOs.stream()
                .map(this::createSingleDevelopmentPlan)
                .toList();
    }

    @Override
    public DevelopmentPlanResponseDTO getDevelopmentPlanById(
            UUID developmentPlanId,
            UUID organizationId,
            UUID branchId
    ) {

        DevelopmentPlan plan =
                developmentPlanRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                developmentPlanId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Development plan not found"
                                ));

        return buildDevelopmentPlanResponse(plan);
    }

    @Override
    public List<DevelopmentPlanResponseDTO> getAllDevelopmentPlans(
            UUID organizationId,
            UUID branchId
    ) {

        return developmentPlanRepository
                .findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildDevelopmentPlanResponse)
                .toList();
    }

    @Override
    public List<DevelopmentPlanResponseDTO> getDevelopmentPlansByEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        getActiveEmployee(
                employeeId,
                organizationId,
                branchId
        );

        return developmentPlanRepository
                .findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildDevelopmentPlanResponse)
                .toList();
    }

    // =========================================================
    // PRIVATE CREATE HELPERS
    // =========================================================
    private GoalResponseDTO createSingleGoal(
            GoalRequestDTO dto
    ) {

        Employee employee = getActiveEmployee(
                dto.getEmployeeId(),
                dto.getOrganizationId(),
                dto.getBranchId()
        );

        ReviewCycle reviewCycle = getReviewCycle(
                dto.getReviewCycleId(),
                dto.getOrganizationId(),
                dto.getBranchId()
        );

        if (
                dto.getDueDate() != null
                        &&
                        dto.getDueDate().isBefore(
                                reviewCycle.getStartDate()
                        )
        ) {

            throw new InvalidRequestException(
                    "Goal due date cannot be before review cycle start date"
            );
        }

        if (
                dto.getDueDate() != null
                        &&
                        dto.getDueDate().isAfter(
                                reviewCycle.getEndDate()
                        )
        ) {

            throw new InvalidRequestException(
                    "Goal due date cannot be after review cycle end date"
            );
        }

        if (
                reviewCycle.getStatus()
                        == ReviewCycle.ReviewCycleStatus.CLOSED
                        || reviewCycle.getStatus()
                        == ReviewCycle.ReviewCycleStatus.ARCHIVED
        ) {

            throw new IllegalStateException(
                    "Goals cannot be created for closed review cycles"
            );
        }

        if (
                dto.getWeight() == null
                        ||
                        dto.getWeight().compareTo(BigDecimal.ZERO) <= 0
        ) {

            throw new InvalidRequestException(
                    "Goal weight must be greater than zero"
            );
        }

        goalRepository
                .findByEmployeeIdAndReviewCycleIdAndTitleAndDeletedAtIsNull(
                        dto.getEmployeeId(),
                        dto.getReviewCycleId(),
                        dto.getTitle()
                )
                .ifPresent(goal -> {
                    throw new IllegalStateException(
                            "Goal already exists for employee"
                    );
                });

        List<Goal> existingGoals =
                goalRepository
                        .findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                dto.getEmployeeId(),
                                dto.getOrganizationId(),
                                dto.getBranchId()
                        );

        BigDecimal existingWeight = existingGoals.stream()
                .filter(goal ->
                        dto.getReviewCycleId()
                                .equals(goal.getReviewCycleId())
                )
                .map(Goal::getWeight)
                .filter(weight -> weight != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalWeight =
                existingWeight.add(
                        dto.getWeight() == null
                                ? BigDecimal.ZERO
                                : dto.getWeight()
                );

        if (
                totalWeight.compareTo(
                        BigDecimal.valueOf(100)
                ) > 0
        ) {

            throw new IllegalStateException(
                    "Total goal weight cannot exceed 100"
            );
        }

        UUID currentUserId =
                currentUserServiceInterface.getCurrentUserId();

        Goal goal =
                PerformanceMapper.toGoalEntity(dto);

        goal.setCreatedAt(LocalDateTime.now());

        goal.setCreatedBy(currentUserId);

        Goal savedGoal =
                goalRepository.save(goal);
        createAuditLog(
                savedGoal.getOrganizationId(),
                savedGoal.getBranchId(),
                "CREATE",
                "GOAL",
                savedGoal.getReferenceId(),
                null,
                Map.of(
                        "title", savedGoal.getTitle(),
                        "employeeId", savedGoal.getEmployeeId()
                )
        );

        String employeeName =
                employee.getFirstName()
                        + " "
                        + employee.getLastName();

        emailServiceInterface.sendGoalAssignedEmail(
                employee.getEmail(),
                employeeName,
                savedGoal.getTitle(),
                savedGoal.getDueDate() != null
                        ? savedGoal.getDueDate().toString()
                        : "Not Specified"
        );

        return buildGoalResponse(savedGoal);
    }

    private PerformanceReviewResponseDTO createSinglePerformanceReview(
            PerformanceReviewRequestDTO dto
    ) {

        Employee employee = getActiveEmployee(
                dto.getEmployeeId(),
                dto.getOrganizationId(),
                dto.getBranchId()
        );

        Employee reviewer = getActiveEmployee(
                dto.getReviewerEmployeeId(),
                dto.getOrganizationId(),
                dto.getBranchId()
        );
        if (
                employee.getManagerId() != null
                        &&
                        !employee.getManagerId().equals(
                                reviewer.getReferenceId()
                        )
        ) {

            throw new InvalidRequestException(
                    "Reviewer must be employee manager"
            );
        }


        if (
                dto.getEmployeeId()
                        .equals(dto.getReviewerEmployeeId())
        ) {

            throw new InvalidRequestException(
                    "Employee cannot review himself"
            );
        }

        ReviewCycle reviewCycle = getReviewCycle(
                dto.getReviewCycleId(),
                dto.getOrganizationId(),
                dto.getBranchId()
        );

        if (
                reviewCycle.getStatus()
                        != ReviewCycle.ReviewCycleStatus.REVIEW_IN_PROGRESS
        ) {

            throw new IllegalStateException(
                    "Performance reviews can be created only during review phase"
            );
        }

        Optional<PerformanceReview> existingReview =
                performanceReviewRepository
                        .findByEmployeeIdAndReviewCycleIdAndDeletedAtIsNull(
                                dto.getEmployeeId(),
                                dto.getReviewCycleId()
                        );

        if (existingReview.isPresent()) {

            throw new IllegalStateException(
                    "Performance review already exists for this employee and review cycle"
            );
        }

        UUID currentUserId =
                currentUserServiceInterface.getCurrentUserId();

        PerformanceReview review =
                PerformanceMapper.toPerformanceReviewEntity(dto);

        review.setCreatedAt(LocalDateTime.now());
        review.setCreatedBy(currentUserId);

        PerformanceReview savedReview =
                performanceReviewRepository.save(review);

        createAuditLog(
                savedReview.getOrganizationId(),
                savedReview.getBranchId(),
                "CREATE",
                "PERFORMANCE_REVIEW",
                savedReview.getReferenceId(),
                null,
                Map.of(
                        "employeeId",
                        savedReview.getEmployeeId()
                )
        );
        String employeeName =
                employee.getFirstName()
                        + " "
                        + employee.getLastName();

        emailServiceInterface.sendPerformanceReviewAssignedEmail(
                employee.getEmail(),
                employeeName,
                reviewCycle.getCycleName()
        );

        return PerformanceMapper.toPerformanceReviewResponse(
                savedReview,
                employee,
                reviewer,
                reviewCycle
        );
    }

    private FeedbackResponseDTO createSingleFeedback(
            FeedbackRequestDTO dto
    ) {

        if (
                dto.getEmployeeId()
                        .equals(dto.getGivenByEmployeeId())
        ) {

            throw new IllegalStateException(
                    "Employee cannot give feedback to self"
            );
        }

        getActiveEmployee(
                dto.getEmployeeId(),
                dto.getOrganizationId(),
                dto.getBranchId()
        );

        getActiveEmployee(
                dto.getGivenByEmployeeId(),
                dto.getOrganizationId(),
                dto.getBranchId()
        );

        UUID currentUserId =
                currentUserServiceInterface.getCurrentUserId();

        Feedback feedback =
                PerformanceMapper.toFeedbackEntity(dto);

        feedback.setCreatedAt(LocalDateTime.now());

        feedback.setCreatedBy(currentUserId);

        Feedback savedFeedback =
                feedbackRepository.save(feedback);

        return buildFeedbackResponse(savedFeedback);
    }

    private DevelopmentPlanResponseDTO createSingleDevelopmentPlan(
            DevelopmentPlanRequestDTO dto
    ) {

        getActiveEmployee(
                dto.getEmployeeId(),
                dto.getOrganizationId(),
                dto.getBranchId()
        );

        if (
                dto.getTargetCompletionDate() != null
                        &&
                        dto.getTargetCompletionDate().isBefore(
                                java.time.LocalDate.now()
                        )
        ) {

            throw new InvalidRequestException(
                    "Target completion date cannot be in the past"
            );
        }

        developmentPlanRepository
                .findByEmployeeIdAndPlanTitleAndDeletedAtIsNull(
                        dto.getEmployeeId(),
                        dto.getPlanTitle()
                )
                .ifPresent(plan -> {
                    throw new IllegalStateException(
                            "Development plan already exists"
                    );
                });


        UUID currentUserId =
                currentUserServiceInterface.getCurrentUserId();
        DevelopmentPlan plan =
                PerformanceMapper.toDevelopmentPlanEntity(dto);

        plan.setCreatedAt(LocalDateTime.now());
        plan.setCreatedBy(currentUserId);

        DevelopmentPlan savedPlan =
                developmentPlanRepository.save(plan);

        Employee employee =
                getActiveEmployee(
                        dto.getEmployeeId(),
                        dto.getOrganizationId(),
                        dto.getBranchId()
                );

        emailServiceInterface
                .sendDevelopmentPlanAssignedEmail(
                        employee.getEmail(),
                        employee.getFirstName()
                                + " "
                                + employee.getLastName(),
                        savedPlan.getPlanTitle(),
                        savedPlan.getTargetCompletionDate() != null
                                ? savedPlan.getTargetCompletionDate().toString()
                                : "Not Specified"
                );

        return buildDevelopmentPlanResponse(savedPlan);
    }
    // =========================================================
    // PRIVATE RESPONSE HELPERS
    // =========================================================

    private ReviewCycleResponseDTO buildReviewCycleResponse(
            ReviewCycle reviewCycle
    ) {

        return PerformanceMapper.toReviewCycleResponse(
                reviewCycle
        );
    }
    private GoalResponseDTO buildGoalResponse(
            Goal goal
    ) {

        Employee employee = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        goal.getEmployeeId(),
                        goal.getOrganizationId(),
                        goal.getBranchId()
                )
                .orElse(null);

        ReviewCycle reviewCycle = reviewCycleRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        goal.getReviewCycleId(),
                        goal.getOrganizationId(),
                        goal.getBranchId()
                )
                .orElse(null);

        return PerformanceMapper.toGoalResponse(
                goal,
                employee,
                reviewCycle
        );
    }

    private PerformanceReviewResponseDTO buildPerformanceReviewResponse(
            PerformanceReview review
    ) {

        Employee employee = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        review.getEmployeeId(),
                        review.getOrganizationId(),
                        review.getBranchId()
                )
                .orElse(null);

        Employee reviewer = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        review.getReviewerEmployeeId(),
                        review.getOrganizationId(),
                        review.getBranchId()
                )
                .orElse(null);

        ReviewCycle reviewCycle = reviewCycleRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        review.getReviewCycleId(),
                        review.getOrganizationId(),
                        review.getBranchId()
                )
                .orElse(null);

        return PerformanceMapper.toPerformanceReviewResponse(
                review,
                employee,
                reviewer,
                reviewCycle
        );
    }

    private FeedbackResponseDTO buildFeedbackResponse(
            Feedback feedback
    ) {

        Employee employee = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        feedback.getEmployeeId(),
                        feedback.getOrganizationId(),
                        feedback.getBranchId()
                )
                .orElse(null);

        Employee givenBy = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        feedback.getGivenByEmployeeId(),
                        feedback.getOrganizationId(),
                        feedback.getBranchId()
                )
                .orElse(null);

        return PerformanceMapper.toFeedbackResponse(
                feedback,
                employee,
                givenBy
        );
    }

    private DevelopmentPlanResponseDTO buildDevelopmentPlanResponse(
            DevelopmentPlan plan
    ) {

        Employee employee = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        plan.getEmployeeId(),
                        plan.getOrganizationId(),
                        plan.getBranchId()
                )
                .orElse(null);

        return PerformanceMapper.toDevelopmentPlanResponse(
                plan,
                employee
        );
    }

    // =========================================================
    // PRIVATE VALIDATION HELPERS
    // =========================================================

    private Goal getGoal(
            UUID goalId,
            UUID organizationId,
            UUID branchId
    ) {

        return goalRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        goalId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Goal not found"
                        ));
    }

    private ReviewCycle getReviewCycle(
            UUID reviewCycleId,
            UUID organizationId,
            UUID branchId
    ) {

        return reviewCycleRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        reviewCycleId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Review cycle not found"
                        ));
    }
    private Employee getActiveEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        Employee employee =
                employeeRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee not found"
                                ));

        if (employee.getStatus() != Employee.EmployeeStatus.ACTIVE) {

            throw new InvalidRequestException(
                    "Employee is not active"
            );
        }

        return employee;
    }

    @Override
    public PerformanceReviewResponseDTO submitSelfReview(
            UUID reviewId,
            UUID organizationId,
            UUID branchId,
            PerformanceReviewWorkflowRequestDTO requestDTO
    ) {

        PerformanceReview review = getPerformanceReview(
                reviewId,
                organizationId,
                branchId
        );

        ReviewCycle cycle =
                getReviewCycle(
                        review.getReviewCycleId(),
                        organizationId,
                        branchId
                );

        if (
                cycle.getStatus()
                        != ReviewCycle.ReviewCycleStatus.REVIEW_IN_PROGRESS
        ) {

            throw new InvalidRequestException(
                    "Review cycle is not in review phase"
            );
        }

        if (
                review.getReviewStatus()
                        != PerformanceReview.ReviewStatus.DRAFT
        ) {

            throw new IllegalStateException(
                    "Only draft reviews can be submitted"
            );
        }

        if (requestDTO.getSelfRating() == null) {

            throw new IllegalArgumentException(
                    "Self rating is required"
            );
        }

        if (
                requestDTO.getSelfRating() < 1
                        || requestDTO.getSelfRating() > 5
        ) {

            throw new IllegalArgumentException(
                    "Self rating must be between 1 and 5"
            );
        }

        review.setSelfRating(
                requestDTO.getSelfRating()
        );

        review.setReviewStatus(
                PerformanceReview.ReviewStatus.SELF_SUBMITTED
        );

        review.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        PerformanceReview savedReview =
                performanceReviewRepository.save(review);

        createAuditLog(
                savedReview.getOrganizationId(),
                savedReview.getBranchId(),
                "SELF_REVIEW_SUBMITTED",
                "PERFORMANCE_REVIEW",
                savedReview.getReferenceId(),
                null,
                Map.of(
                        "selfRating",
                        savedReview.getSelfRating()
                )
        );

        Employee employee =
                getActiveEmployee(
                        review.getEmployeeId(),
                        organizationId,
                        branchId
                );

        Employee manager =
                getActiveEmployee(
                        review.getReviewerEmployeeId(),
                        organizationId,
                        branchId
                );

        emailServiceInterface.sendSelfReviewSubmittedEmail(
                manager.getEmail(),
                employee.getFirstName()
                        + " "
                        + employee.getLastName()
        );
        return buildPerformanceReviewResponse(savedReview);
    }
    @Override
    public PerformanceReviewResponseDTO managerEvaluateReview(
            UUID reviewId,
            UUID organizationId,
            UUID branchId,
            PerformanceReviewWorkflowRequestDTO requestDTO
    ) {

        PerformanceReview review = getPerformanceReview(
                reviewId,
                organizationId,
                branchId
        );

        ReviewCycle cycle =
                getReviewCycle(
                        review.getReviewCycleId(),
                        organizationId,
                        branchId
                );

        if (
                cycle.getStatus()
                        != ReviewCycle.ReviewCycleStatus.REVIEW_IN_PROGRESS
        ) {

            throw new InvalidRequestException(
                    "Review cycle is not in review phase"
            );
        }

        if (
                review.getReviewStatus()
                        != PerformanceReview.ReviewStatus.SELF_SUBMITTED
        ) {

            throw new IllegalStateException(
                    "Only self-submitted reviews can be manager reviewed"
            );
        }

        if (requestDTO.getManagerRating() == null) {

            throw new IllegalArgumentException(
                    "Manager rating is required"
            );
        }

        if (
                requestDTO.getManagerRating() < 1
                        || requestDTO.getManagerRating() > 5
        ) {

            throw new IllegalArgumentException(
                    "Manager rating must be between 1 and 5"
            );
        }

        review.setManagerRating(
                requestDTO.getManagerRating()
        );

        review.setReviewComments(
                requestDTO.getReviewComments()
        );

        review.setReviewStatus(
                PerformanceReview.ReviewStatus.MANAGER_REVIEW
        );

        review.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        PerformanceReview savedReview =
                performanceReviewRepository.save(review);

        createAuditLog(
                savedReview.getOrganizationId(),
                savedReview.getBranchId(),
                "MANAGER_REVIEW",
                "PERFORMANCE_REVIEW",
                savedReview.getReferenceId(),
                null,
                Map.of(
                        "managerRating",
                        savedReview.getManagerRating()
                )
        );

        return buildPerformanceReviewResponse(savedReview);
    }

    @Override
    public PerformanceReviewResponseDTO finalizeReview(
            UUID reviewId,
            UUID organizationId,
            UUID branchId,
            PerformanceReviewWorkflowRequestDTO requestDTO
    ) {

        PerformanceReview review = getPerformanceReview(
                reviewId,
                organizationId,
                branchId
        );

        ReviewCycle cycle =
                getReviewCycle(
                        review.getReviewCycleId(),
                        organizationId,
                        branchId
                );

        if (
                cycle.getStatus()
                        != ReviewCycle.ReviewCycleStatus.REVIEW_IN_PROGRESS
        ) {

            throw new InvalidRequestException(
                    "Review cycle is not in review phase"
            );
        }

        if (
                review.getReviewStatus()
                        != PerformanceReview.ReviewStatus.MANAGER_REVIEW
        ) {

            throw new IllegalStateException(
                    "Only manager-reviewed reviews can be finalized"
            );
        }

        if (review.getSelfRating() == null) {

            throw new IllegalStateException(
                    "Self review not completed"
            );
        }

        if (review.getManagerRating() == null) {

            throw new IllegalStateException(
                    "Manager review not completed"
            );
        }

        double selfRating = review.getSelfRating();
        double managerRating = review.getManagerRating();

        List<Goal> employeeGoals =
                goalRepository
                        .findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                review.getEmployeeId(),
                                organizationId,
                                branchId
                        )
                        .stream()
                        .filter(goal ->
                                review.getReviewCycleId()
                                        .equals(goal.getReviewCycleId())
                        )
                        .toList();

        double weightedScore = employeeGoals.stream()
                .filter(goal ->
                        goal.getCompletionPercent() != null
                                && goal.getWeight() != null
                )
                .mapToDouble(goal ->
                        goal.getCompletionPercent().doubleValue()
                                * goal.getWeight().doubleValue()
                )
                .sum();

        double totalWeight = employeeGoals.stream()
                .filter(goal -> goal.getWeight() != null)
                .mapToDouble(goal ->
                        goal.getWeight().doubleValue()
                )
                .sum();

        double kpiScore =
                totalWeight == 0
                        ? 0
                        : weightedScore / totalWeight;

        review.setGoalKpiScore(kpiScore);

        double kpiRating = kpiScore / 20.0;
        if (kpiRating > 5) {
            kpiRating = 5;
        }

        if (kpiRating < 0) {
            kpiRating = 0;
        }


        double finalRating =
                (managerRating * 0.60)
                        + (selfRating * 0.10)
                        + (kpiRating * 0.30);

        finalRating =
                Math.round(finalRating * 100.0) / 100.0;

        review.setFinalRating(finalRating);

        review.setRatingBand(
                determineRatingBand(finalRating)
        );

        review.setReviewStatus(
                PerformanceReview.ReviewStatus.FINALIZED
        );

        review.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        PerformanceReview savedReview =
                performanceReviewRepository.save(review);

        createAuditLog(
                savedReview.getOrganizationId(),
                savedReview.getBranchId(),
                "FINALIZE",
                "PERFORMANCE_REVIEW",
                savedReview.getReferenceId(),
                null,
                Map.of(
                        "finalRating",
                        savedReview.getFinalRating(),
                        "ratingBand",
                        savedReview.getRatingBand()
                )
        );

        Employee employee =
                getActiveEmployee(
                        review.getEmployeeId(),
                        organizationId,
                        branchId
                );

        emailServiceInterface
                .sendPerformanceReviewFinalizedEmail(
                        employee.getEmail(),
                        employee.getFirstName()
                                + " "
                                + employee.getLastName(),
                        String.valueOf(
                                savedReview.getFinalRating()
                        ),
                        savedReview.getRatingBand()
                );

        return buildPerformanceReviewResponse(savedReview);
    }


    @Override
    public PerformanceReviewResponseDTO rejectReview(
            UUID reviewId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    ) {

        PerformanceReview review = getPerformanceReview(
                reviewId,
                organizationId,
                branchId
        );

        if (
                review.getReviewStatus()
                        == PerformanceReview.ReviewStatus.FINALIZED
        ) {

            throw new IllegalStateException(
                    "Finalized reviews cannot be rejected"
            );
        }

        review.setReviewStatus(
                PerformanceReview.ReviewStatus.REJECTED
        );

        review.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        PerformanceReview savedReview =
                performanceReviewRepository.save(review);

        return buildPerformanceReviewResponse(savedReview);
    }

    private PerformanceReview getPerformanceReview(
            UUID reviewId,
            UUID organizationId,
            UUID branchId
    ) {

        return performanceReviewRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        reviewId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Performance review not found"
                        ));
    }

//
//    private void validateGoalWeights(
//            UUID employeeId,
//            UUID reviewCycleId,
//            BigDecimal newWeight
//    ) {
//
//        List<Goal> existingGoals =
//                goalRepository.findAllByReviewCycleIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
//                        reviewCycleId,
//                        null,
//                        null
//                );
//
//        BigDecimal existingWeight = existingGoals.stream()
//                .map(Goal::getWeight)
//                .filter(weight -> weight != null)
//                .reduce(BigDecimal.ZERO, BigDecimal::add);
//
//        BigDecimal totalWeight =
//                existingWeight.add(
//                        newWeight == null
//                                ? BigDecimal.ZERO
//                                : newWeight
//                );
//
//        if (
//                totalWeight.compareTo(
//                        BigDecimal.valueOf(100)
//                ) > 0
//        ) {
//
//            throw new IllegalStateException(
//                    "Total goal weight cannot exceed 100"
//            );
//        }
//    }

    @Override
    public DevelopmentPlanResponseDTO startDevelopmentPlan(
            UUID planId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    ) {

        DevelopmentPlan plan = getDevelopmentPlan(
                planId,
                organizationId,
                branchId
        );

        if (
                plan.getPlanStatus()
                        != DevelopmentPlan.PlanStatus.PLANNED
        ) {

            throw new IllegalStateException(
                    "Only planned development plans can be started"
            );
        }

        plan.setPlanStatus(
                DevelopmentPlan.PlanStatus.IN_PROGRESS
        );

        plan.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        DevelopmentPlan savedPlan =
                developmentPlanRepository.save(plan);

        return buildDevelopmentPlanResponse(savedPlan);
    }

    @Override
    public DevelopmentPlanResponseDTO submitDevelopmentPlanReview(
            UUID planId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    ) {

        DevelopmentPlan plan = getDevelopmentPlan(
                planId,
                organizationId,
                branchId
        );

        if (
                plan.getPlanStatus()
                        != DevelopmentPlan.PlanStatus.IN_PROGRESS
        ) {

            throw new IllegalStateException(
                    "Only in-progress plans can be reviewed"
            );
        }

        plan.setPlanStatus(
                DevelopmentPlan.PlanStatus.UNDER_REVIEW
        );

        plan.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        DevelopmentPlan savedPlan =
                developmentPlanRepository.save(plan);

        return buildDevelopmentPlanResponse(savedPlan);
    }

    @Override
    public DevelopmentPlanResponseDTO completeDevelopmentPlan(
            UUID planId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    ) {

        DevelopmentPlan plan = getDevelopmentPlan(
                planId,
                organizationId,
                branchId
        );

        if (
                plan.getPlanStatus()
                        != DevelopmentPlan.PlanStatus.UNDER_REVIEW
        ) {

            throw new IllegalStateException(
                    "Only reviewed plans can be completed"
            );
        }

        plan.setPlanStatus(
                DevelopmentPlan.PlanStatus.COMPLETED
        );

        plan.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        DevelopmentPlan savedPlan =
                developmentPlanRepository.save(plan);

        return buildDevelopmentPlanResponse(savedPlan);
    }

    @Override
    public DevelopmentPlanResponseDTO cancelDevelopmentPlan(
            UUID planId,
            UUID organizationId,
            UUID branchId,
            GoalStatusUpdateRequestDTO requestDTO
    ) {

        DevelopmentPlan plan = getDevelopmentPlan(
                planId,
                organizationId,
                branchId
        );

        if (
                plan.getPlanStatus()
                        == DevelopmentPlan.PlanStatus.COMPLETED
        ) {

            throw new IllegalStateException(
                    "Completed plans cannot be cancelled"
            );
        }

        plan.setPlanStatus(
                DevelopmentPlan.PlanStatus.CANCELLED
        );

        plan.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        DevelopmentPlan savedPlan =
                developmentPlanRepository.save(plan);

        return buildDevelopmentPlanResponse(savedPlan);
    }

    private DevelopmentPlan getDevelopmentPlan(
            UUID planId,
            UUID organizationId,
            UUID branchId
    ) {

        return developmentPlanRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        planId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Development plan not found"
                        ));
    }


    @Override
    public PerformanceDashboardResponseDTO getPerformanceDashboard(
            UUID organizationId,
            UUID branchId
    ) {

        List<Goal> goals =
                goalRepository.findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                );

        List<PerformanceReview> reviews =
                performanceReviewRepository
                        .findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                organizationId,
                                branchId
                        );

        List<DevelopmentPlan> plans =
                developmentPlanRepository
                        .findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                organizationId,
                                branchId
                        );

        List<Employee> employees =
                employeeRepository
                        .findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                organizationId,
                                branchId
                        );

        List<EmployeePerformanceDashboardResponseDTO>
                employeePerformanceSummary =
                new ArrayList<>();

        long totalGoals = goals.size();

        long completedGoals = goals.stream()
                .filter(goal ->
                        goal.getStatus() == Goal.GoalStatus.COMPLETED
                )
                .count();

        long inProgressGoals = goals.stream()
                .filter(goal ->
                        goal.getStatus() == Goal.GoalStatus.IN_PROGRESS
                )
                .count();

        double goalCompletionRate =
                totalGoals == 0
                        ? 0.0
                        : (completedGoals * 100.0)
                        / totalGoals;

        long totalReviews = reviews.size();

        long finalizedReviews = reviews.stream()
                .filter(review ->
                        review.getReviewStatus()
                                == PerformanceReview.ReviewStatus.FINALIZED
                )
                .count();

        long pendingReviews = reviews.stream()
                .filter(review ->
                        review.getReviewStatus()
                                != PerformanceReview.ReviewStatus.FINALIZED
                )
                .count();

        double averageRating = reviews.stream()
                .filter(review -> review.getFinalRating() != null)
                .mapToDouble(PerformanceReview::getFinalRating)
                .average()
                .orElse(0.0);

        String organizationPerformanceStatus;

        if (averageRating >= 4.5) {

            organizationPerformanceStatus = "EXCELLENT";

        } else if (averageRating >= 4.0) {

            organizationPerformanceStatus = "GOOD";

        } else if (averageRating >= 3.0) {

            organizationPerformanceStatus = "AVERAGE";

        } else {

            organizationPerformanceStatus = "NEEDS_ATTENTION";
        }

        long outstandingEmployees = reviews.stream()
                .filter(review ->
                        "OUTSTANDING".equalsIgnoreCase(
                                review.getRatingBand()
                        )
                )
                .count();

        long exceedsExpectationEmployees = reviews.stream()
                .filter(review ->
                        "EXCEEDS_EXPECTATIONS".equalsIgnoreCase(
                                review.getRatingBand()
                        )
                )
                .count();

        long meetsExpectationEmployees = reviews.stream()
                .filter(review ->
                        "MEETS_EXPECTATIONS".equalsIgnoreCase(
                                review.getRatingBand()
                        )
                )
                .count();

        long needsImprovementEmployees = reviews.stream()
                .filter(review ->
                        "NEEDS_IMPROVEMENT".equalsIgnoreCase(
                                review.getRatingBand()
                        )
                )
                .count();

        long unsatisfactoryEmployees = reviews.stream()
                .filter(review ->
                        "UNSATISFACTORY".equalsIgnoreCase(
                                review.getRatingBand()
                        )
                )
                .count();

        long activePlans = plans.stream()
                .filter(plan ->
                        plan.getPlanStatus()
                                == DevelopmentPlan.PlanStatus.IN_PROGRESS
                )
                .count();

        long completedPlans = plans.stream()
                .filter(plan ->
                        plan.getPlanStatus()
                                == DevelopmentPlan.PlanStatus.COMPLETED
                )
                .count();

        for (Employee employee : employees) {

            List<Goal> employeeGoals =
                    goalRepository
                            .findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    employee.getReferenceId(),
                                    organizationId,
                                    branchId
                            );

            List<PerformanceReview> employeeReviews =
                    performanceReviewRepository
                            .findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    employee.getReferenceId(),
                                    organizationId,
                                    branchId
                            );

            List<DevelopmentPlan> employeePlans =
                    developmentPlanRepository
                            .findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    employee.getReferenceId(),
                                    organizationId,
                                    branchId
                            );

            long employeeTotalGoals =
                    employeeGoals.size();

            long employeeCompletedGoals =
                    employeeGoals.stream()
                            .filter(goal ->
                                    goal.getStatus()
                                            == Goal.GoalStatus.COMPLETED
                            )
                            .count();

            long employeeInProgressGoals =
                    employeeGoals.stream()
                            .filter(goal ->
                                    goal.getStatus()
                                            == Goal.GoalStatus.IN_PROGRESS
                            )
                            .count();

            long employeeActivePlans =
                    employeePlans.stream()
                            .filter(plan ->
                                    plan.getPlanStatus()
                                            == DevelopmentPlan.PlanStatus.IN_PROGRESS
                            )
                            .count();

            long employeeCompletedPlans =
                    employeePlans.stream()
                            .filter(plan ->
                                    plan.getPlanStatus()
                                            == DevelopmentPlan.PlanStatus.COMPLETED
                            )
                            .count();

            PerformanceReview latestReview =
                    employeeReviews.stream()
                            .max(
                                    Comparator.comparing(
                                            PerformanceReview::getCreatedAt
                                    )
                            )
                            .orElse(null);

            if (
                    employeeTotalGoals > 0
                            || latestReview != null
                            || !employeePlans.isEmpty()
            ) {
                employeePerformanceSummary.add(
                        EmployeePerformanceDashboardResponseDTO.builder()
                                .employeeId(
                                        employee.getReferenceId()
                                )
                                .employeeName(
                                        employee.getFirstName()
                                                + " "
                                                + employee.getLastName()
                                )
                                .finalRating(
                                        latestReview != null
                                                ? latestReview.getFinalRating()
                                                : null
                                )
                                .ratingBand(
                                        latestReview != null
                                                ? latestReview.getRatingBand()
                                                : null
                                )
                                .goalKpiScore(
                                        latestReview != null
                                                ? latestReview.getGoalKpiScore()
                                                : null
                                )
                                .totalGoals(
                                        employeeTotalGoals
                                )
                                .completedGoals(
                                        employeeCompletedGoals
                                )
                                .inProgressGoals(
                                        employeeInProgressGoals
                                )
                                .reviewStatus(
                                        latestReview != null
                                                ? latestReview
                                                .getReviewStatus()
                                                .name()
                                                : null
                                )
                                .activeDevelopmentPlans(
                                        employeeActivePlans
                                )
                                .completedDevelopmentPlans(
                                        employeeCompletedPlans
                                )
                                .build()
                );
            }
        }

        employeePerformanceSummary.sort(
                Comparator.comparing(
                        EmployeePerformanceDashboardResponseDTO::getFinalRating,
                        Comparator.nullsLast(
                                Comparator.reverseOrder()
                        )
                )
        );

        String topPerformerName = null;

        Double topPerformerRating = null;

        if (!employeePerformanceSummary.isEmpty()) {

            EmployeePerformanceDashboardResponseDTO topPerformer =
                    employeePerformanceSummary.get(0);

            topPerformerName =
                    topPerformer.getEmployeeName();

            topPerformerRating =
                    topPerformer.getFinalRating();
        }

        return PerformanceDashboardResponseDTO.builder()
                .totalGoals(totalGoals)
                .completedGoals(completedGoals)
                .inProgressGoals(inProgressGoals)
                .totalReviews(totalReviews)
                .finalizedReviews(finalizedReviews)
                .pendingReviews(pendingReviews)
                .averageRating(averageRating)
                .activeDevelopmentPlans(activePlans)
                .completedDevelopmentPlans(completedPlans)
                .employeePerformanceSummary(
                        employeePerformanceSummary
                )
                .topPerformerName(
                        topPerformerName
                )

                .topPerformerRating(
                        topPerformerRating
                )
                .outstandingEmployees(
                        outstandingEmployees
                )
                .goalCompletionRate(
                        goalCompletionRate
                )
                .exceedsExpectationEmployees(
                        exceedsExpectationEmployees
                )

                .meetsExpectationEmployees(
                        meetsExpectationEmployees
                )

                .needsImprovementEmployees(
                        needsImprovementEmployees
                )

                .unsatisfactoryEmployees(
                        unsatisfactoryEmployees
                )
                .organizationPerformanceStatus(
                        organizationPerformanceStatus
                )
                .build();
    }


    private String determineRatingBand(double rating) {

        if (rating >= 4.5) {
            return "OUTSTANDING";
        }

        if (rating >= 4.0) {
            return "EXCEEDS_EXPECTATIONS";
        }

        if (rating >= 3.0) {
            return "MEETS_EXPECTATIONS";
        }

        if (rating >= 2.0) {
            return "NEEDS_IMPROVEMENT";
        }

        return "UNSATISFACTORY";
    }

    private void createAuditLog(
            UUID organizationId,
            UUID branchId,
            String actionType,
            String tableName,
            UUID recordId,
            Map<String, Object> oldValues,
            Map<String, Object> newValues
    ) {

        AuditLogRequestDTO auditDTO =
                AuditLogRequestDTO.builder()
                        .organizationId(organizationId)
                        .branchId(branchId)
                        .actionType(actionType)
                        .tableName(tableName)
                        .recordId(recordId)
                        .oldValues(oldValues)
                        .newValues(newValues)
                        .build();

        auditLogServiceInterface.createAuditLog(auditDTO);
    }
}
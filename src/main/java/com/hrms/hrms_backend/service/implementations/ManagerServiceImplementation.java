package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.entity.*;
import com.hrms.hrms_backend.mapper.*;
import com.hrms.hrms_backend.repository.*;
import com.hrms.hrms_backend.service.interfaces.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.repository.AttendanceRegularizationRepository;
import com.hrms.hrms_backend.service.interfaces.AttendanceServiceInterface;
import com.hrms.hrms_backend.entity.PerformanceReview;
import com.hrms.hrms_backend.mapper.PerformanceMapper;

@Service
@RequiredArgsConstructor
public class ManagerServiceImplementation implements ManagerServiceInterface {

    private final CurrentUserServiceInterface currentUserServiceInterface;
    private final LeaveServiceInterface leaveServiceInterface;
    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final AttendanceRepository attendanceRepository;
    private final AttendanceServiceInterface attendanceServiceInterface;
    private final SeparationServiceInterface separationServiceInterface;
    private final GoalRepository goalRepository;
    private final PerformanceServiceInterface performanceServiceInterface;
    private final PerformanceReviewRepository
            performanceReviewRepository;
    private final ReviewCycleRepository reviewCycleRepository;

    private final AssetServiceInterface assetServiceInterface;

    private final AssetAssignmentRepository assetAssignmentRepository;

    private final AssetReturnRequestRepository assetReturnRequestRepository;

    private final AssetRepository assetRepository;



    private final SeparationRepository separationRepository;
    private final AttendanceRegularizationRepository
            attendanceRegularizationRepository;

    @Override
    public List<EmployeeResponseDTO> getMyTeamMembers() {

        UUID managerId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        List<Employee> teamMembers =
                employeeRepository.findByManagerIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        managerId,
                        organizationId,
                        branchId
                );

        return teamMembers.stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    @Override
    public List<LeaveRequestResponseDTO> getPendingLeavesForMyTeam() {

        UUID managerId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        List<LeaveRequest> appliedLeaves =
                leaveRequestRepository.findByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                        organizationId,
                        branchId,
                        LeaveRequest.LeaveStatus.APPLIED
                );

        return appliedLeaves.stream()
                .filter(leaveRequest ->
                        employeeRepository
                                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                        leaveRequest.getEmployeeId(),
                                        organizationId,
                                        branchId
                                )
                                .map(employee ->
                                        employee.getManagerId() != null &&
                                                employee.getManagerId().equals(managerId)
                                )
                                .orElse(false)
                )
                .map(leaveRequest -> {

                    Employee employee = employeeRepository
                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    leaveRequest.getEmployeeId(),
                                    organizationId,
                                    branchId
                            )
                            .orElse(null);

                    Employee reviewer = employeeRepository
                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    managerId,
                                    organizationId,
                                    branchId
                            )
                            .orElse(null);

                    var leaveType = leaveTypeRepository
                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    leaveRequest.getLeaveTypeId(),
                                    organizationId,
                                    branchId
                            )
                            .orElse(null);

                    return LeaveMapper.toLeaveRequestResponse(
                            leaveRequest,
                            employee,
                            reviewer,
                            leaveType
                    );
                })
                .toList();
    }

    @Override
    public LeaveRequestResponseDTO approveLeave(
            UUID leaveRequestId,
            ManagerLeaveReviewRequestDTO requestDTO
    ) {

        UUID managerId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        LeaveReviewRequestDTO leaveReviewRequestDTO =
                LeaveReviewRequestDTO.builder()
                        .reviewerComments(requestDTO.getReviewerComments())
                        .build();

        return leaveServiceInterface.approveLeave(
                leaveRequestId,
                leaveReviewRequestDTO,
                organizationId,
                branchId
        );
    }

    @Override
    public LeaveRequestResponseDTO rejectLeave(
            UUID leaveRequestId,
            ManagerLeaveReviewRequestDTO requestDTO
    ) {

        UUID managerId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        LeaveReviewRequestDTO leaveReviewRequestDTO =
                LeaveReviewRequestDTO.builder()
                        .reviewerComments(requestDTO.getReviewerComments())
                        .build();

        return leaveServiceInterface.rejectLeave(
                leaveRequestId,
                leaveReviewRequestDTO,
                organizationId,
                branchId
        );
    }
    @Override
    public List<AttendanceRegularizationResponseDTO>
    getPendingRegularizations() {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        List<Employee> teamMembers =
                employeeRepository
                        .findByManagerIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                managerId,
                                organizationId,
                                branchId
                        );

        if (teamMembers.isEmpty()) {
            return List.of();
        }

        List<UUID> employeeIds =
                teamMembers.stream()
                        .map(Employee::getReferenceId)
                        .toList();

        return attendanceRegularizationRepository
                .findByEmployeeIdInAndStatusAndDeletedAtIsNull(
                        employeeIds,
                        AttendanceRegularization.ApprovalStatus.PENDING
                )
                .stream()
                .map(regularization -> {

                    Employee employee =
                            teamMembers.stream()
                                    .filter(emp ->
                                            emp.getReferenceId().equals(
                                                    regularization.getEmployeeId()
                                            )
                                    )
                                    .findFirst()
                                    .orElse(null);

                    return AttendanceMapper.toRegularizationResponse(
                            regularization,
                            employee,
                            null
                    );
                })
                .toList();
    }
    @Override
    public AttendanceRegularizationResponseDTO
    approveRegularization(
            UUID requestId,
            AttendanceRegularizationReviewDTO dto
    ) {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        AttendanceRegularization request =
                attendanceRegularizationRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                requestId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new InvalidRequestException(
                                        "Regularization request not found"
                                )
                        );

        Employee employee =
                employeeRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                request.getEmployeeId(),
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new InvalidRequestException(
                                        "Employee not found"
                                )
                        );

        if (!managerId.equals(employee.getManagerId())) {

            throw new InvalidRequestException(
                    "You can approve only your team members requests"
            );
        }

        return attendanceServiceInterface
                .approveRegularization(
                        requestId,
                        dto,
                        organizationId,
                        branchId
                );
    }

    @Override
    public AttendanceRegularizationResponseDTO
    rejectRegularization(
            UUID requestId,
            AttendanceRegularizationReviewDTO dto
    ) {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        AttendanceRegularization request =
                attendanceRegularizationRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                requestId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new InvalidRequestException(
                                        "Regularization request not found"
                                )
                        );

        Employee employee =
                employeeRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                request.getEmployeeId(),
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new InvalidRequestException(
                                        "Employee not found"
                                )
                        );

        if (!managerId.equals(employee.getManagerId())) {

            throw new InvalidRequestException(
                    "You can reject only your team members requests"
            );
        }

        return attendanceServiceInterface
                .rejectRegularization(
                        requestId,
                        dto,
                        organizationId,
                        branchId
                );
    }

    @Override
    public List<AttendanceResponseDTO> getTeamAttendance() {

        UUID managerId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        List<Employee> teamMembers =
                employeeRepository.findByManagerIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        managerId,
                        organizationId,
                        branchId
                );

        List<UUID> employeeIds = teamMembers.stream()
                .map(Employee::getReferenceId)
                .toList();

        if (employeeIds.isEmpty()) {
            return List.of();
        }

        List<Attendance> attendanceList =
                attendanceRepository
                        .findByEmployeeIdInAndDeletedAtIsNullOrderByAttendanceDateDesc(employeeIds);

        return attendanceList.stream()
                .map(attendance -> {

                    Employee employee = teamMembers.stream()
                            .filter(emp ->
                                    emp.getReferenceId().equals(attendance.getEmployeeId())
                            )
                            .findFirst()
                            .orElse(null);

                    return AttendanceMapper.toAttendanceResponse(
                            attendance,
                            employee
                    );
                })
                .toList();
    }

    @Override
    public List<SeparationResponseDTO>
    getPendingSeparationRequests() {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        List<SeparationRequest> requests =
                separationRepository
                        .findByManagerIdAndOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNullOrderByCreatedAtDesc(
                                managerId,
                                organizationId,
                                branchId,
                                SeparationRequest.SeparationStatus.REQUESTED
                        );

        return requests.stream()
                .filter(request -> {

                    Employee employee =
                            employeeRepository
                                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                            request.getEmployeeId(),
                                            organizationId,
                                            branchId
                                    )
                                    .orElse(null);

                    return employee != null
                            && managerId.equals(employee.getManagerId());
                })
                .map(request -> {

                    Employee employee =
                            employeeRepository
                                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                            request.getEmployeeId(),
                                            organizationId,
                                            branchId
                                    )
                                    .orElse(null);

                    return SeparationMapper
                            .toResponse(request, employee);
                })
                .toList();
    }

    @Override
    public SeparationResponseDTO approveSeparation(
            UUID requestId,
            SeparationReviewRequestDTO dto
    ) {

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        return separationServiceInterface
                .managerApproveSeparation(
                        requestId,
                        dto
                );
    }

    @Override
    public SeparationResponseDTO rejectSeparation(
            UUID requestId,
            SeparationReviewRequestDTO dto
    ) {

        return separationServiceInterface
                .managerRejectSeparation(
                        requestId,
                        dto
                );
    }

    @Override
    public List<GoalResponseDTO> getPendingGoals() {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        List<Employee> teamMembers =
                employeeRepository
                        .findByManagerIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                managerId,
                                organizationId,
                                branchId
                        );

        List<UUID> employeeIds =
                teamMembers.stream()
                        .map(Employee::getReferenceId)
                        .toList();

        return goalRepository
                .findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .filter(goal ->
                        employeeIds.contains(goal.getEmployeeId())
                )
                .filter(goal ->
                        goal.getStatus() == Goal.GoalStatus.SUBMITTED
                )
                .map(goal -> {

                    Employee employee =
                            teamMembers.stream()
                                    .filter(emp ->
                                            emp.getReferenceId().equals(
                                                    goal.getEmployeeId()
                                            )
                                    )
                                    .findFirst()
                                    .orElse(null);

                    return PerformanceMapper.toGoalResponse(
                            goal,
                            employee,
                            null
                    );
                })
                .toList();
    }

    @Override
    public GoalResponseDTO approveGoal(
            UUID goalId,
            GoalStatusUpdateRequestDTO dto
    ) {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        Goal goal =
                goalRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                goalId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new InvalidRequestException(
                                        "Goal not found"
                                )
                        );

        Employee employee =
                employeeRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                goal.getEmployeeId(),
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new InvalidRequestException(
                                        "Employee not found"
                                )
                        );

        if (!managerId.equals(employee.getManagerId())) {

            throw new InvalidRequestException(
                    "You can approve only your team members goals"
            );
        }

        return performanceServiceInterface
                .approveGoal(
                        goalId,
                        organizationId,
                        branchId,
                        dto
                );
    }

    @Override
    public GoalResponseDTO rejectGoal(
            UUID goalId,
            GoalStatusUpdateRequestDTO dto
    ) {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        Goal goal =
                goalRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                goalId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new InvalidRequestException(
                                        "Goal not found"
                                )
                        );

        Employee employee =
                employeeRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                goal.getEmployeeId(),
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new InvalidRequestException(
                                        "Employee not found"
                                )
                        );

        if (!managerId.equals(employee.getManagerId())) {

            throw new InvalidRequestException(
                    "You can reject only your team members goals"
            );
        }

        return performanceServiceInterface
                .rejectGoal(
                        goalId,
                        organizationId,
                        branchId,
                        dto
                );
    }

    @Override
    public List<GoalResponseDTO> getTeamGoals() {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        List<Employee> teamMembers =
                employeeRepository
                        .findByManagerIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                managerId,
                                organizationId,
                                branchId
                        );

        if (teamMembers.isEmpty()) {
            return List.of();
        }

        List<UUID> employeeIds =
                teamMembers.stream()
                        .map(Employee::getReferenceId)
                        .toList();

        return goalRepository
                .findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .filter(goal ->
                        employeeIds.contains(goal.getEmployeeId())
                )
                .map(goal -> {

                    Employee employee =
                            teamMembers.stream()
                                    .filter(emp ->
                                            emp.getReferenceId().equals(
                                                    goal.getEmployeeId()
                                            )
                                    )
                                    .findFirst()
                                    .orElse(null);

                    return PerformanceMapper.toGoalResponse(
                            goal,
                            employee,
                            null
                    );
                })
                .toList();
    }

    @Override
    public List<GoalResponseDTO> getEmployeeGoals(
            UUID employeeId
    ) {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        Employee employee =
                employeeRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new InvalidRequestException(
                                        "Employee not found"
                                )
                        );

        if (!managerId.equals(employee.getManagerId())) {

            throw new InvalidRequestException(
                    "Employee is not part of your team"
            );
        }

        return performanceServiceInterface
                .getGoalsByEmployee(
                        employeeId,
                        organizationId,
                        branchId
                );
    }

    @Override
    public ManagerDashboardResponseDTO getManagerDashboard() {

        UUID managerId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        List<Employee> teamMembers =
                employeeRepository.findByManagerIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        managerId,
                        organizationId,
                        branchId
                );

        int pendingLeaveRequests = 0;
        int todayPresent = 0;
        int todayAbsent = 0;
        int todayOnLeave = 0;

        LocalDate today = LocalDate.now();

        for (Employee teamMember : teamMembers) {

            UUID employeeId = teamMember.getReferenceId();

            pendingLeaveRequests += leaveRequestRepository
                    .findByEmployeeIdAndStatusAndDeletedAtIsNull(
                            employeeId,
                            LeaveRequest.LeaveStatus.APPLIED
                    )
                    .size();

            Attendance attendance =
                    attendanceRepository
                            .findByEmployeeIdAndAttendanceDateAndDeletedAtIsNull(
                                    employeeId,
                                    today
                            )
                            .orElse(null);

            if (attendance != null) {

                if (attendance.getStatus() == Attendance.AttendanceStatusType.PRESENT) {
                    todayPresent++;
                } else if (attendance.getStatus() == Attendance.AttendanceStatusType.ABSENT) {
                    todayAbsent++;
                } else if (attendance.getStatus() == Attendance.AttendanceStatusType.ON_LEAVE) {
                    todayOnLeave++;
                }
            }
        }

        return ManagerDashboardResponseDTO.builder()
                .totalTeamMembers(teamMembers.size())
                .pendingLeaveRequests(pendingLeaveRequests)
                .todayPresent(todayPresent)
                .todayAbsent(todayAbsent)
                .todayOnLeave(todayOnLeave)
                .build();
    }




    @Override
    public List<PerformanceReviewResponseDTO>
    getPendingPerformanceReviews() {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        return performanceReviewRepository
                .findAllByReviewerEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        managerId,
                        organizationId,
                        branchId
                )
                .stream()
                .filter(review ->
                        review.getReviewStatus()
                                == PerformanceReview.ReviewStatus.SELF_SUBMITTED
                )
                .map(review -> {

                    Employee employee =
                            employeeRepository
                                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                            review.getEmployeeId(),
                                            organizationId,
                                            branchId
                                    )
                                    .orElse(null);

                    Employee reviewer =
                            employeeRepository
                                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                            review.getReviewerEmployeeId(),
                                            organizationId,
                                            branchId
                                    )
                                    .orElse(null);

                    ReviewCycle reviewCycle =
                            reviewCycleRepository
                                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                            review.getReviewCycleId(),
                                            organizationId,
                                            branchId
                                    )
                                    .orElse(null);

                    return PerformanceMapper.toPerformanceReviewResponse(
                            review,
                            employee,
                            reviewer,
                            reviewCycle
                    );
                })
                .toList();
    }

    @Override
    public PerformanceReviewResponseDTO
    evaluatePerformanceReview(
            UUID reviewId,
            PerformanceReviewWorkflowRequestDTO dto
    ) {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        PerformanceReview review =
                performanceReviewRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                reviewId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new InvalidRequestException(
                                        "Performance review not found"
                                )
                        );

        if (!managerId.equals(review.getReviewerEmployeeId())) {

            throw new InvalidRequestException(
                    "You can review only your team reviews"
            );
        }

        return performanceServiceInterface
                .managerEvaluateReview(
                        reviewId,
                        organizationId,
                        branchId,
                        dto
                );
    }

    @Override
    public PerformanceReviewResponseDTO
    finalizePerformanceReview(
            UUID reviewId,
            PerformanceReviewWorkflowRequestDTO dto
    ) {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        PerformanceReview review =
                performanceReviewRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                reviewId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new InvalidRequestException(
                                        "Performance review not found"
                                )
                        );

        if (!managerId.equals(review.getReviewerEmployeeId())) {

            throw new InvalidRequestException(
                    "You can finalize only your team reviews"
            );
        }

        return performanceServiceInterface
                .finalizeReview(
                        reviewId,
                        organizationId,
                        branchId,
                        dto
                );
    }

    @Override
    public List<PerformanceReviewResponseDTO>
    getTeamPerformanceReviews() {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        List<Employee> teamMembers =
                employeeRepository
                        .findByManagerIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                managerId,
                                organizationId,
                                branchId
                        );

        if (teamMembers.isEmpty()) {
            return List.of();
        }

        List<UUID> employeeIds =
                teamMembers.stream()
                        .map(Employee::getReferenceId)
                        .toList();

        return performanceReviewRepository
                .findAllByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .filter(review ->
                        employeeIds.contains(review.getEmployeeId())
                )
                .map(review -> {

                    Employee employee =
                            teamMembers.stream()
                                    .filter(emp ->
                                            emp.getReferenceId().equals(
                                                    review.getEmployeeId()
                                            )
                                    )
                                    .findFirst()
                                    .orElse(null);

                    Employee reviewer =
                            employeeRepository
                                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                            review.getReviewerEmployeeId(),
                                            organizationId,
                                            branchId
                                    )
                                    .orElse(null);

                    ReviewCycle reviewCycle =
                            reviewCycleRepository
                                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                            review.getReviewCycleId(),
                                            organizationId,
                                            branchId
                                    )
                                    .orElse(null);

                    return PerformanceMapper.toPerformanceReviewResponse(
                            review,
                            employee,
                            reviewer,
                            reviewCycle
                    );
                })
                .toList();
    }

    @Override
    public List<PerformanceReviewResponseDTO>
    getEmployeePerformanceReviews(
            UUID employeeId
    ) {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        Employee employee =
                employeeRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new InvalidRequestException(
                                        "Employee not found"
                                )
                        );

        if (!managerId.equals(employee.getManagerId())) {

            throw new InvalidRequestException(
                    "Employee is not part of your team"
            );
        }

        return performanceServiceInterface
                .getReviewsByEmployee(
                        employeeId,
                        organizationId,
                        branchId
                );
    }

    @Override
    public List<DevelopmentPlanResponseDTO>
    getTeamDevelopmentPlans() {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        List<Employee> teamMembers =
                employeeRepository
                        .findByManagerIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                managerId,
                                organizationId,
                                branchId
                        );

        if (teamMembers.isEmpty()) {
            return List.of();
        }

        List<UUID> employeeIds =
                teamMembers.stream()
                        .map(Employee::getReferenceId)
                        .toList();

        return performanceServiceInterface
                .getAllDevelopmentPlans(
                        organizationId,
                        branchId
                )
                .stream()
                .filter(plan ->
                        employeeIds.contains(plan.getEmployeeId())
                )
                .toList();
    }

    @Override
    public List<DevelopmentPlanResponseDTO>
    getEmployeeDevelopmentPlans(
            UUID employeeId
    ) {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        Employee employee =
                employeeRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new InvalidRequestException(
                                        "Employee not found"
                                )
                        );

        if (!managerId.equals(employee.getManagerId())) {

            throw new InvalidRequestException(
                    "Employee is not part of your team"
            );
        }

        return performanceServiceInterface
                .getDevelopmentPlansByEmployee(
                        employeeId,
                        organizationId,
                        branchId
                );
    }

    @Override
    public List<AssetAssignmentResponseDTO> getTeamAssets() {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        List<Employee> teamMembers =
                employeeRepository
                        .findByManagerIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                managerId,
                                organizationId,
                                branchId
                        );

        List<UUID> employeeIds =
                teamMembers.stream()
                        .map(Employee::getReferenceId)
                        .toList();

        return assetAssignmentRepository
                .findByEmployeeIdInAndDeletedAtIsNullOrderByCreatedAtDesc(
                        employeeIds
                )
                .stream()
                .map(assignment -> {

                    Asset asset =
                            assetRepository
                                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                            assignment.getAssetId(),
                                            organizationId,
                                            branchId
                                    )
                                    .orElse(null);

                    Employee employee =
                            teamMembers.stream()
                                    .filter(emp ->
                                            emp.getReferenceId().equals(
                                                    assignment.getEmployeeId()
                                            )
                                    )
                                    .findFirst()
                                    .orElse(null);

                    return AssetMapper.toAssetAssignmentResponse(
                            assignment,
                            asset,
                            employee
                    );
                })
                .toList();
    }

    @Override
    public List<AssetAssignmentResponseDTO> getEmployeeAssets(
            UUID employeeId
    ) {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        Employee employee =
                employeeRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new InvalidRequestException(
                                        "Employee not found"
                                )
                        );

        if (!managerId.equals(employee.getManagerId())) {

            throw new InvalidRequestException(
                    "Employee does not belong to your team"
            );
        }

        return assetServiceInterface
                .getEmployeeAssetAssignments(
                        employeeId,
                        organizationId,
                        branchId
                );
    }

    @Override
    public List<AssetReturnRequestResponseDTO>
    getPendingAssetReturnRequests() {

        UUID managerId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        List<Employee> teamMembers =
                employeeRepository
                        .findByManagerIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                managerId,
                                organizationId,
                                branchId
                        );

        List<UUID> employeeIds =
                teamMembers.stream()
                        .map(Employee::getReferenceId)
                        .toList();

        return assetReturnRequestRepository
                .findAllByEmployeeIdInAndStatusAndDeletedAtIsNull(
                        employeeIds,
                        AssetReturnRequest.ReturnRequestStatus.PENDING
                )
                .stream()
                .map(request -> {

                    Asset asset =
                            assetRepository
                                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                            request.getAssetId(),
                                            organizationId,
                                            branchId
                                    )
                                    .orElse(null);

                    Employee employee =
                            teamMembers.stream()
                                    .filter(emp ->
                                            emp.getReferenceId().equals(
                                                    request.getEmployeeId()
                                            )
                                    )
                                    .findFirst()
                                    .orElse(null);

                    return AssetMapper.toAssetReturnRequestResponse(
                            request,
                            asset,
                            employee
                    );
                })
                .toList();
    }

    @Override
    public AssetReturnRequestResponseDTO
    approveAssetReturnRequest(
            UUID requestId,
            AssetReturnRequestApprovalDTO dto
    ) {

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        return assetServiceInterface
                .approveReturnRequest(
                        requestId,
                        organizationId,
                        branchId,
                        dto
                );
    }

    @Override
    public AssetReturnRequestResponseDTO
    rejectAssetReturnRequest(
            UUID requestId,
            AssetReturnRequestApprovalDTO dto
    ) {

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        return assetServiceInterface
                .rejectReturnRequest(
                        requestId,
                        organizationId,
                        branchId,
                        dto
                );
    }

    //get leaves history by date
    @Override
    public ManagerDashboardResponseDTO getManagerDashboardByDate(LocalDate date) {

        UUID managerId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        List<Employee> teamMembers =
                employeeRepository.findByManagerIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        managerId,
                        organizationId,
                        branchId
                );

        int pendingLeaveRequests = 0;
        int todayPresent = 0;
        int todayAbsent = 0;
        int todayOnLeave = 0;

        for (Employee teamMember : teamMembers) {

            UUID employeeId = teamMember.getReferenceId();

            pendingLeaveRequests += leaveRequestRepository
                    .findByEmployeeIdAndStatusAndDeletedAtIsNull(
                            employeeId,
                            LeaveRequest.LeaveStatus.APPLIED
                    )
                    .size();

            Attendance attendance =
                    attendanceRepository
                            .findByEmployeeIdAndAttendanceDateAndDeletedAtIsNull(
                                    employeeId,
                                    date
                            )
                            .orElse(null);

            if (attendance != null) {
                if (attendance.getStatus() == Attendance.AttendanceStatusType.PRESENT) {
                    todayPresent++;
                } else if (attendance.getStatus() == Attendance.AttendanceStatusType.ABSENT) {
                    todayAbsent++;
                } else if (attendance.getStatus() == Attendance.AttendanceStatusType.ON_LEAVE) {
                    todayOnLeave++;
                }
            }
        }

        return ManagerDashboardResponseDTO.builder()
                .totalTeamMembers(teamMembers.size())
                .pendingLeaveRequests(pendingLeaveRequests)
                .todayPresent(todayPresent)
                .todayAbsent(todayAbsent)
                .todayOnLeave(todayOnLeave)
                .build();
    }
}
package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.entity.*;
import com.hrms.hrms_backend.exception.DuplicateResourceException;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.OnboardingMapper;
import com.hrms.hrms_backend.repository.*;
import com.hrms.hrms_backend.service.interfaces.OnboardingServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.hrms.hrms_backend.service.interfaces.EmailServiceInterface;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;

@Service
@RequiredArgsConstructor
public class OnboardingServiceImplementation implements OnboardingServiceInterface {

    private final OnboardingRepository onboardingRepository;
    private final OnboardingTaskRepository onboardingTaskRepository;
    private final ApplicationRepository applicationRepository;
    private final EmployeeRepository employeeRepository;
    private final OfferLetterRepository offerLetterRepository;
    private final CandidateRepository candidateRepository;
    private final EmailServiceInterface emailService;
    private final CurrentUserServiceInterface currentUserServiceInterface;


    @Override
    public List<OnboardingResponseDTO> createOnboardings(
            List<OnboardingCreateRequestDTO> requestDTOs
    ) {
        return requestDTOs.stream()
                .map(this::createSingleOnboarding)
                .toList();
    }

    @Override
    public OnboardingResponseDTO getOnboardingById(
            UUID onboardingId,
            UUID organizationId,
            UUID branchId
    ) {
        Onboarding onboarding = getActiveOnboarding(onboardingId, organizationId, branchId);
        return buildOnboardingResponse(onboarding);
    }

    @Override
    public List<OnboardingResponseDTO> getAllOnboardings(
            UUID organizationId,
            UUID branchId
    ) {
        return onboardingRepository
                .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(organizationId, branchId)
                .stream()
                .map(this::buildOnboardingResponse)
                .toList();
    }

    @Override
    public OnboardingResponseDTO updateOnboardingStatus(
            UUID onboardingId,
            UUID organizationId,
            UUID branchId,
            OnboardingStatusUpdateRequestDTO dto
    ) {

        Onboarding onboarding =
                getActiveOnboarding(
                        onboardingId,
                        organizationId,
                        branchId
                );

        // Prevent duplicate completion
        if ("COMPLETED".equalsIgnoreCase(onboarding.getStatus())
                && "COMPLETED".equalsIgnoreCase(dto.getStatus())) {

            throw new InvalidRequestException(
                    "Onboarding is already completed"
            );
        }

        // Validate all tasks before onboarding completion
        if ("COMPLETED".equalsIgnoreCase(dto.getStatus())) {

            List<OnboardingTask> tasks =
                    onboardingTaskRepository
                            .findAllByOnboardingIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    onboardingId,
                                    organizationId,
                                    branchId
                            );

            boolean pendingTasksExist =
                    tasks.stream()
                            .anyMatch(task ->
                                    !"COMPLETED".equalsIgnoreCase(
                                            task.getStatus()
                                    )
                            );

            if (pendingTasksExist) {
                throw new InvalidRequestException(
                        "All onboarding tasks must be completed before onboarding can be completed"
                );
            }
        }

        onboarding.setStatus(dto.getStatus());
        onboarding.setModifiedAt(LocalDateTime.now());

        onboarding.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        Onboarding updated =
                onboardingRepository.save(onboarding);

        if ("COMPLETED".equalsIgnoreCase(
                updated.getStatus()
        )) {

            Application application =
                    applicationRepository
                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    updated.getApplicationId(),
                                    organizationId,
                                    branchId
                            )
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Application not found"
                                    )
                            );

            Candidate candidate =
                    candidateRepository
                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    application.getCandidateId(),
                                    organizationId,
                                    branchId
                            )
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Candidate not found"
                                    )
                            );

            String candidateName =
                    candidate.getFirstName()
                            + (
                            candidate.getLastName() != null
                                    ? " " + candidate.getLastName()
                                    : ""
                    );

            emailService.sendOnboardingCompletedEmail(
                    candidate.getEmail(),
                    candidateName
            );
        }

        return buildOnboardingResponse(updated);
    }
    @Override
    public OnboardingResponseDTO linkEmployeeToOnboarding(
            UUID onboardingId,
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {
        Onboarding onboarding = getActiveOnboarding(onboardingId, organizationId, branchId);

        if (!"COMPLETED".equalsIgnoreCase(onboarding.getStatus())) {
            throw new InvalidRequestException("Employee can be linked only after onboarding is COMPLETED");
        }

        if (onboarding.getEmployeeId() != null) {
            throw new DuplicateResourceException("Employee already linked to this onboarding");
        }

        Employee employee = getActiveEmployee(employeeId, organizationId, branchId);

        onboarding.setEmployeeId(employee.getReferenceId());
        onboarding.setModifiedAt(LocalDateTime.now());
        onboarding.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        Onboarding updated = onboardingRepository.save(onboarding);

        return buildOnboardingResponse(updated);
    }

    @Override
    public List<OnboardingTaskResponseDTO> createOnboardingTasks(
            List<OnboardingTaskCreateRequestDTO> requestDTOs
    ) {
        return requestDTOs.stream()
                .map(this::createSingleTask)
                .toList();
    }

    @Override
    public List<OnboardingTaskResponseDTO> getTasksByOnboardingId(
            UUID onboardingId,
            UUID organizationId,
            UUID branchId
    ) {
        getActiveOnboarding(onboardingId, organizationId, branchId);

        return onboardingTaskRepository
                .findAllByOnboardingIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        onboardingId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildTaskResponse)
                .toList();
    }
    @Override
    public OnboardingTaskResponseDTO updateOnboardingTaskStatus(
            UUID taskId,
            UUID organizationId,
            UUID branchId,
            OnboardingTaskStatusUpdateRequestDTO dto
    ) {

        OnboardingTask task =
                onboardingTaskRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                taskId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Onboarding task not found"
                                )
                        );

        List<String> validStatuses = List.of(
                "PENDING",
                "IN_PROGRESS",
                "COMPLETED"
        );

        String newStatus =
                dto.getStatus().toUpperCase();

        if (!validStatuses.contains(
                newStatus
        )) {

            throw new InvalidRequestException(
                    "Invalid task status: "
                            + dto.getStatus()
            );
        }

        if ("COMPLETED".equalsIgnoreCase(
                task.getStatus()
        ) &&
                "COMPLETED".equalsIgnoreCase(
                        newStatus
                )) {

            throw new InvalidRequestException(
                    "Task is already completed"
            );
        }

        task.setStatus(
                newStatus
        );

        task.setModifiedAt(
                LocalDateTime.now()
        );

        task.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        OnboardingTask updated =
                onboardingTaskRepository.save(
                        task
                );

        return buildTaskResponse(
                updated
        );
    }

    private OnboardingResponseDTO createSingleOnboarding(OnboardingCreateRequestDTO dto) {

        Application application = applicationRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        dto.getApplicationId(),
                        dto.getOrganizationId(),
                        dto.getBranchId()
                )
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        OfferLetter offerLetter = offerLetterRepository
                .findByApplicationIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        application.getReferenceId(),
                        dto.getOrganizationId(),
                        dto.getBranchId()
                )
                .orElseThrow(() -> new ResourceNotFoundException("Offer letter not found for this application"));

        if (offerLetter.getStatus() != OfferLetter.OfferStatus.ACCEPTED) {
            throw new InvalidRequestException("Onboarding allowed only for accepted offers");
        }

        if (onboardingRepository.existsByApplicationIdAndDeletedAtIsNull(application.getReferenceId())) {
            throw new DuplicateResourceException("Onboarding already exists for this application");
        }

//        Employee employee = null;
//        if (dto.getEmployeeId() != null) {
//            employee = getActiveEmployee(dto.getEmployeeId(), dto.getOrganizationId(), dto.getBranchId());
//        }

        Employee buddyEmployee = null;
        if (dto.getBuddyEmployeeId() != null) {
            buddyEmployee = getActiveEmployee(dto.getBuddyEmployeeId(), dto.getOrganizationId(), dto.getBranchId());
        }

        Onboarding onboarding = OnboardingMapper.toOnboardingEntity(dto);
        onboarding.setCreatedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        Onboarding saved = onboardingRepository.save(onboarding);

        Candidate candidate =
                candidateRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                application.getCandidateId(),
                                dto.getOrganizationId(),
                                dto.getBranchId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Candidate not found"
                                )
                        );

        String candidateName =
                candidate.getFirstName()
                        + (
                        candidate.getLastName() != null
                                ? " " + candidate.getLastName()
                                : ""
                );

        emailService.sendDocumentSubmissionRequestEmail(
                candidate.getEmail(),
                candidateName
        );

        emailService.sendOnboardingStartedEmail(
                candidate.getEmail(),
                candidateName,
                saved.getJoiningDate(),
                saved.getOrientationDate()
        );

        return OnboardingMapper.toOnboardingResponse(
                saved,
                application,
                null,
                buddyEmployee
        );
    }

    private OnboardingTaskResponseDTO createSingleTask(OnboardingTaskCreateRequestDTO dto) {

        Onboarding onboarding = getActiveOnboarding(
                dto.getOnboardingId(),
                dto.getOrganizationId(),
                dto.getBranchId()
        );

        Employee assignedEmployee = null;
        if (dto.getAssignedToEmployeeId() != null) {
            assignedEmployee = getActiveEmployee(
                    dto.getAssignedToEmployeeId(),
                    dto.getOrganizationId(),
                    dto.getBranchId()
            );
        }

        OnboardingTask task = OnboardingMapper.toOnboardingTaskEntity(
                dto,
                onboarding,
                assignedEmployee
        );

        task.setCreatedBy(
                currentUserServiceInterface.getCurrentUserId()
        );

        OnboardingTask saved = onboardingTaskRepository.save(task);

        return OnboardingMapper.toOnboardingTaskResponse(saved, assignedEmployee);
    }

    private Onboarding getActiveOnboarding(
            UUID onboardingId,
            UUID organizationId,
            UUID branchId
    ) {
        return onboardingRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        onboardingId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Onboarding not found"));
    }

    private Employee getActiveEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {
        return employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
    }

    private OnboardingResponseDTO buildOnboardingResponse(Onboarding onboarding) {

        Application application = onboarding.getApplicationId() == null
                ? null
                : applicationRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        onboarding.getApplicationId(),
                        onboarding.getOrganizationId(),
                        onboarding.getBranchId()
                )
                .orElse(null);

        Employee employee = onboarding.getEmployeeId() == null
                ? null
                : employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        onboarding.getEmployeeId(),
                        onboarding.getOrganizationId(),
                        onboarding.getBranchId()
                )
                .orElse(null);

        Employee buddyEmployee = onboarding.getBuddyEmployeeId() == null
                ? null
                : employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        onboarding.getBuddyEmployeeId(),
                        onboarding.getOrganizationId(),
                        onboarding.getBranchId()
                )
                .orElse(null);

        return OnboardingMapper.toOnboardingResponse(
                onboarding,
                application,
                employee,
                buddyEmployee
        );
    }

    private OnboardingTaskResponseDTO buildTaskResponse(OnboardingTask task) {

        Employee assignedEmployee = task.getAssignedToEmployeeId() == null
                ? null
                : employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        task.getAssignedToEmployeeId(),
                        task.getOrganizationId(),
                        task.getBranchId()
                )
                .orElse(null);

        return OnboardingMapper.toOnboardingTaskResponse(task, assignedEmployee);
    }


    @Override
    public OnboardingDashboardResponseDTO getDashboard(
            UUID organizationId,
            UUID branchId
    ) {

        return OnboardingDashboardResponseDTO.builder()

                .totalOnboardings(
                        onboardingRepository
                                .countByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                        organizationId,
                                        branchId
                                )
                )

                .pendingOnboardings(
                        onboardingRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        "PENDING"
                                )
                )

                .inProgressOnboardings(
                        onboardingRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        "IN_PROGRESS"
                                )
                )

                .completedOnboardings(
                        onboardingRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        "COMPLETED"
                                )
                )

                .totalTasks(
                        onboardingTaskRepository
                                .countByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                        organizationId,
                                        branchId
                                )
                )

                .pendingTasks(
                        onboardingTaskRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        "PENDING"
                                )
                )

                .completedTasks(
                        onboardingTaskRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        "COMPLETED"
                                )
                )

                .overdueTasks(
                        onboardingTaskRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDueDateBeforeAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        "PENDING",
                                        LocalDate.now()
                                )
                )

                .build();
    }@Override
    public List<OnboardingTaskResponseDTO> bulkUpdateOnboardingTaskStatus(
            UUID organizationId,
            UUID branchId,
            List<OnboardingTaskBulkStatusUpdateRequestDTO> requestDTOs
    ) {

        List<String> validStatuses = List.of(
                "PENDING",
                "IN_PROGRESS",
                "COMPLETED"
        );

        return requestDTOs.stream()
                .map(dto -> {

                    OnboardingTask task =
                            onboardingTaskRepository
                                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                            dto.getTaskId(),
                                            organizationId,
                                            branchId
                                    )
                                    .orElseThrow(() ->
                                            new ResourceNotFoundException(
                                                    "Onboarding task not found"
                                            )
                                    );

                    String newStatus =
                            dto.getStatus().toUpperCase();

                    if (!validStatuses.contains(newStatus)) {

                        throw new InvalidRequestException(
                                "Invalid task status: " + dto.getStatus()
                        );
                    }

                    if ("COMPLETED".equalsIgnoreCase(
                            task.getStatus()
                    ) &&
                            "COMPLETED".equalsIgnoreCase(
                                    newStatus
                            )) {

                        throw new InvalidRequestException(
                                "Task is already completed"
                        );
                    }

                    task.setStatus(newStatus);

                    task.setModifiedAt(
                            LocalDateTime.now()
                    );

                    task.setModifiedBy(
                            currentUserServiceInterface.getCurrentUserId()
                    );

                    OnboardingTask updated =
                            onboardingTaskRepository.save(
                                    task
                            );

                    return buildTaskResponse(
                            updated
                    );

                })
                .toList();
    }

}
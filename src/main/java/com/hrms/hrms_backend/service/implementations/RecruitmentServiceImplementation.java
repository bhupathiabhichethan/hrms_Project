package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.entity.*;
import com.hrms.hrms_backend.exception.DuplicateResourceException;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.RecruitmentMapper;
import com.hrms.hrms_backend.repository.*;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;
import com.hrms.hrms_backend.service.interfaces.EmailServiceInterface;
import com.hrms.hrms_backend.service.interfaces.RecruitmentServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;

@Service
@RequiredArgsConstructor
public class RecruitmentServiceImplementation implements RecruitmentServiceInterface {

    private final CandidateRepository candidateRepository;
    private final JobPostingRepository jobPostingRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final OfferLetterRepository offerLetterRepository;

    private final JobRepository jobRepository;
    private final DepartmentRepository departmentRepository;
    private final PositionRepository positionRepository;
    private final EmployeeRepository employeeRepository;
    private final EmailServiceInterface emailServiceInterface;
    private final CurrentUserServiceInterface currentUserServiceInterface;


    @Override
    public List<CandidateResponseDTO> createCandidates(
            List<CandidateCreateRequestDTO> requestDTOs
    ) {

        UUID currentUserId =
                currentUserServiceInterface
                        .getCurrentUserId();

        List<Candidate> candidates = requestDTOs.stream()
                .map(requestDTO -> {

                    boolean exists = candidateRepository
                            .existsByBranchIdAndEmailIgnoreCaseAndDeletedAtIsNull(
                                    requestDTO.getBranchId(),
                                    requestDTO.getEmail()
                            );

                    if (exists) {
                        throw new DuplicateResourceException(
                                "Candidate already exists with this email: " + requestDTO.getEmail()
                        );
                    }

                    Candidate candidate = RecruitmentMapper.toCandidateEntity(requestDTO);
                    candidate.setCreatedAt(LocalDateTime.now());
                    candidate.setCreatedBy(currentUserId);

                    return candidate;
                })
                .toList();

        return candidateRepository.saveAll(candidates)
                .stream()
                .map(RecruitmentMapper::toCandidateResponse)
                .toList();
    }

    @Override
    public List<CandidateResponseDTO> getCandidates(
            UUID organizationId,
            UUID branchId
    ) {

        return candidateRepository
                .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .map(RecruitmentMapper::toCandidateResponse)
                .toList();
    }

    @Override
    public List<JobPostingResponseDTO> createJobPostings(
            List<JobPostingCreateRequestDTO> requestDTOs
    ) {

        UUID currentUserId =
                currentUserServiceInterface
                        .getCurrentUserId();

        List<JobPosting> jobPostings = requestDTOs.stream()
                .map(requestDTO -> {

                    boolean exists = jobPostingRepository
                            .existsByBranchIdAndTitleIgnoreCaseAndDeletedAtIsNull(
                                    requestDTO.getBranchId(),
                                    requestDTO.getTitle()
                            );

                    if (exists) {
                        throw new DuplicateResourceException(
                                "Job posting already exists with this title: " + requestDTO.getTitle()
                        );
                    }

                    if (requestDTO.getOpenings() == null || requestDTO.getOpenings() <= 0) {
                        throw new InvalidRequestException("Openings must be greater than zero");
                    }

                    getActiveJob(
                            requestDTO.getJobId(),
                            requestDTO.getOrganizationId(),
                            requestDTO.getBranchId()
                    );

                    getActiveDepartment(
                            requestDTO.getDepartmentId(),
                            requestDTO.getOrganizationId(),
                            requestDTO.getBranchId()
                    );

                    getActivePosition(
                            requestDTO.getPositionId(),
                            requestDTO.getOrganizationId(),
                            requestDTO.getBranchId()
                    );

                    JobPosting jobPosting = RecruitmentMapper.toJobPostingEntity(requestDTO);
                    jobPosting.setCreatedAt(LocalDateTime.now());
                    jobPosting.setCreatedBy(currentUserId);

                    return jobPosting;
                })
                .toList();

        return jobPostingRepository.saveAll(jobPostings)
                .stream()
                .map(this::buildJobPostingResponse)
                .toList();
    }

    @Override
    public List<JobPostingResponseDTO> getJobPostings(
            UUID organizationId,
            UUID branchId
    ) {

        return jobPostingRepository
                .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildJobPostingResponse)
                .toList();
    }

    @Override
    public List<ApplicationResponseDTO> applyForJobs(
            List<ApplicationCreateRequestDTO> requestDTOs
    ) {

        return requestDTOs.stream()
                .map(this::applySingleJob)
                .toList();
    }

    @Override
    public List<ApplicationResponseDTO> getApplicationsByCandidate(
            UUID candidateId,
            UUID organizationId,
            UUID branchId
    ) {

        getActiveCandidate(candidateId, organizationId, branchId);

        return applicationRepository
                .findByCandidateIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        candidateId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildApplicationResponse)
                .toList();
    }

    @Override
    public List<ApplicationResponseDTO> getApplicationsByJobPosting(
            UUID jobPostingId,
            UUID organizationId,
            UUID branchId
    ) {

        getActiveJobPosting(jobPostingId, organizationId, branchId);

        return applicationRepository
                .findByJobPostingIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        jobPostingId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildApplicationResponse)
                .toList();
    }

    @Override
    public List<InterviewResponseDTO> scheduleInterviews(
            List<InterviewScheduleRequestDTO> requestDTOs
    ) {

        return requestDTOs.stream()
                .map(this::scheduleSingleInterview)
                .toList();
    }

    @Override
    public InterviewResponseDTO submitInterviewFeedback(
            UUID interviewId,
            UUID organizationId,
            UUID branchId,
            InterviewFeedbackRequestDTO requestDTO
    ) {

        UUID currentUserId =
                currentUserServiceInterface
                        .getCurrentUserId();
        Interview interview = getActiveInterview(interviewId, organizationId, branchId);

        if (requestDTO.getRating() == null) {
            throw new InvalidRequestException("Rating is required");
        }

        interview.setFeedback(requestDTO.getFeedback());
        interview.setRating(requestDTO.getRating());
        interview.setModifiedAt(LocalDateTime.now());
        interview.setModifiedBy(currentUserId);

        Interview updatedInterview = interviewRepository.save(interview);

//        Application application = getActiveApplication(
//                updatedInterview.getApplicationId(),
//                organizationId,
//                branchId
//        );
//
//        application.setStatus(
//                Application.ApplicationStatus.SELECTED
//        );
//
//        application.setModifiedAt(LocalDateTime.now());
//        application.setModifiedBy(requestDTO.getModifiedBy());
//
//        applicationRepository.save(application);

        Employee interviewer = updatedInterview.getInterviewerEmployeeId() == null
                ? null
                : employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        updatedInterview.getInterviewerEmployeeId(),
                        organizationId,
                        branchId
                )
                .orElse(null);

        return RecruitmentMapper.toInterviewResponse(updatedInterview, interviewer);
    }

    @Override
    public List<InterviewResponseDTO> getInterviewsByApplication(
            UUID applicationId,
            UUID organizationId,
            UUID branchId
    ) {

        getActiveApplication(applicationId, organizationId, branchId);

        return interviewRepository
                .findByApplicationIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        applicationId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(interview -> {

                    Employee interviewer = interview.getInterviewerEmployeeId() == null
                            ? null
                            : employeeRepository
                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    interview.getInterviewerEmployeeId(),
                                    organizationId,
                                    branchId
                            )
                            .orElse(null);

                    return RecruitmentMapper.toInterviewResponse(interview, interviewer);
                })
                .toList();
    }

    @Override
    public List<OfferLetterResponseDTO> createOfferLetters(
            List<OfferLetterCreateRequestDTO> requestDTOs
    ) {

        return requestDTOs.stream()
                .map(this::createSingleOfferLetter)
                .toList();
    }

    @Override
    public OfferLetterResponseDTO updateOfferStatus(
            UUID offerLetterId,
            UUID organizationId,
            UUID branchId,
            OfferStatusUpdateRequestDTO requestDTO
    ) {
        UUID currentUserId =
                currentUserServiceInterface
                        .getCurrentUserId();

        OfferLetter offerLetter = getActiveOfferLetter(
                offerLetterId,
                organizationId,
                branchId
        );

        if (requestDTO.getStatus() == null) {
            throw new InvalidRequestException("Offer status is required");
        }

        offerLetter.setStatus(requestDTO.getStatus());
        offerLetter.setModifiedAt(LocalDateTime.now());
        offerLetter.setModifiedBy(currentUserId);

        OfferLetter updatedOfferLetter = offerLetterRepository.save(offerLetter);

        if (requestDTO.getStatus() == OfferLetter.OfferStatus.SENT) {

            sendOfferLetterEmail(updatedOfferLetter);

        }

        Application application = getActiveApplication(
                updatedOfferLetter.getApplicationId(),
                organizationId,
                branchId
        );

        if (requestDTO.getStatus() == OfferLetter.OfferStatus.SENT) {

            application.setStatus(
                    Application.ApplicationStatus.OFFERED
            );

        } else if (requestDTO.getStatus() == OfferLetter.OfferStatus.ACCEPTED) {

            application.setStatus(
                    Application.ApplicationStatus.HIRED
            );

        } else if (
                requestDTO.getStatus() == OfferLetter.OfferStatus.DECLINED
                        || requestDTO.getStatus() == OfferLetter.OfferStatus.EXPIRED
        ) {

            application.setStatus(
                    Application.ApplicationStatus.REJECTED
            );
        }

        application.setModifiedAt(LocalDateTime.now());
        application.setModifiedBy(currentUserId);

        applicationRepository.save(application);

        Position position = updatedOfferLetter.getOfferedPositionId() == null
                ? null
                : positionRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        updatedOfferLetter.getOfferedPositionId(),
                        organizationId,
                        branchId
                )
                .orElse(null);

        return RecruitmentMapper.toOfferLetterResponse(updatedOfferLetter, position);
    }

    @Override
    public OfferLetterResponseDTO getOfferByApplication(
            UUID applicationId,
            UUID organizationId,
            UUID branchId
    ) {

        getActiveApplication(applicationId, organizationId, branchId);

        OfferLetter offerLetter = offerLetterRepository
                .findByApplicationIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        applicationId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("Offer letter not found for this application"));

        Position position = offerLetter.getOfferedPositionId() == null
                ? null
                : positionRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        offerLetter.getOfferedPositionId(),
                        organizationId,
                        branchId
                )
                .orElse(null);

        return RecruitmentMapper.toOfferLetterResponse(offerLetter, position);
    }

    private ApplicationResponseDTO applySingleJob(
            ApplicationCreateRequestDTO requestDTO
    ) {

        UUID currentUserId =
                currentUserServiceInterface
                        .getCurrentUserId();
        Candidate candidate = getActiveCandidate(
                requestDTO.getCandidateId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId()
        );

        JobPosting jobPosting = getActiveJobPosting(
                requestDTO.getJobPostingId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId()
        );

        boolean exists = applicationRepository
                .existsByCandidateIdAndJobPostingIdAndDeletedAtIsNull(
                        candidate.getReferenceId(),
                        jobPosting.getReferenceId()
                );

        if (exists) {
            throw new DuplicateResourceException(
                    "Candidate already applied for this job posting"
            );
        }

        Application application = RecruitmentMapper.toApplicationEntity(
                requestDTO,
                candidate,
                jobPosting
        );

        application.setCreatedAt(LocalDateTime.now());
        application.setCreatedBy(currentUserId);

        Application savedApplication = applicationRepository.save(application);

        return RecruitmentMapper.toApplicationResponse(
                savedApplication,
                candidate,
                jobPosting
        );
    }

    private InterviewResponseDTO scheduleSingleInterview(
            InterviewScheduleRequestDTO requestDTO
    ) {

        UUID currentUserId =
                currentUserServiceInterface
                        .getCurrentUserId();
        Application application = getActiveApplication(
                requestDTO.getApplicationId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId()
        );

        Employee interviewer = getActiveEmployee(
                requestDTO.getInterviewerEmployeeId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId()
        );

        if (application.getStatus() == Application.ApplicationStatus.REJECTED ||
                application.getStatus() == Application.ApplicationStatus.HIRED) {
            throw new InvalidRequestException(
                    "Interview cannot be scheduled for rejected or hired application"
            );
        }

        Interview interview = RecruitmentMapper.toInterviewEntity(
                requestDTO,
                application,
                interviewer
        );

        interview.setCreatedAt(LocalDateTime.now());
        interview.setCreatedBy(currentUserId);

        Interview savedInterview = interviewRepository.save(interview);

        application.setStatus(Application.ApplicationStatus.INTERVIEW);
        application.setModifiedAt(LocalDateTime.now());
        application.setModifiedBy(currentUserId);
//        application.setModifiedBy(requestDTO.getCreatedBy());

        applicationRepository.save(application);

        return RecruitmentMapper.toInterviewResponse(savedInterview, interviewer);
    }

    private OfferLetterResponseDTO createSingleOfferLetter(
            OfferLetterCreateRequestDTO requestDTO
    ) {
        UUID currentUserId =
                currentUserServiceInterface
                        .getCurrentUserId();

        Application application = getActiveApplication(
                requestDTO.getApplicationId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId()
        );

        Position position = getActivePosition(
                requestDTO.getOfferedPositionId(),
                requestDTO.getOrganizationId(),
                requestDTO.getBranchId()
        );

        boolean exists = offerLetterRepository.existsByApplicationIdAndDeletedAtIsNull(
                application.getReferenceId()
        );

        if (exists) {
            throw new DuplicateResourceException(
                    "Offer letter already exists for this application"
            );
        }

        if (application.getStatus() != Application.ApplicationStatus.SELECTED) {

            throw new InvalidRequestException(
                    "Offer letter can only be generated for selected candidates"
            );
        }

        OfferLetter offerLetter = RecruitmentMapper.toOfferLetterEntity(
                requestDTO,
                application,
                position
        );


        offerLetter.setCreatedAt(LocalDateTime.now());
        offerLetter.setCreatedBy(currentUserId);

        OfferLetter savedOfferLetter = offerLetterRepository.save(offerLetter);

        Candidate candidate =
                candidateRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                application.getCandidateId(),
                                requestDTO.getOrganizationId(),
                                requestDTO.getBranchId()
                        )
                        .orElse(null);

//        if (candidate != null
//                && candidate.getEmail() != null
//                && !candidate.getEmail().isBlank()) {
//
//            try {
//
//                emailServiceInterface.sendEmail(
//                        candidate.getEmail(),
//                        "Offer Letter Generated",
//                        "Dear "
//                                + candidate.getFirstName()
//                                + ",\n\n"
//                                + "Congratulations!\n\n"
//                                + "Your offer letter has been generated for the position: "
//                                + position.getPositionTitle()
//                                + ".\n\n"
//                                + "Please contact HR for further details.\n\n"
//                                + "Regards,\n"
//                                + "HR Team"
//                );
//
//            } catch (Exception ex) {
//
//                System.out.println(
//                        "Failed to send offer letter email: "
//                                + ex.getMessage()
//                );
//            }
//        }

//        application.setStatus(Application.ApplicationStatus.OFFERED);
        application.setModifiedAt(LocalDateTime.now());
        application.setModifiedBy(currentUserId);
//        application.setModifiedBy(requestDTO.getCreatedBy());

//        applicationRepository.save(application);

        return RecruitmentMapper.toOfferLetterResponse(savedOfferLetter, position);
    }

    private Candidate getActiveCandidate(
            UUID candidateId,
            UUID organizationId,
            UUID branchId
    ) {

        return candidateRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        candidateId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found"));
    }

    private JobPosting getActiveJobPosting(
            UUID jobPostingId,
            UUID organizationId,
            UUID branchId
    ) {

        return jobPostingRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        jobPostingId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found"));
    }

    private Application getActiveApplication(
            UUID applicationId,
            UUID organizationId,
            UUID branchId
    ) {

        return applicationRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        applicationId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
    }

    private Interview getActiveInterview(
            UUID interviewId,
            UUID organizationId,
            UUID branchId
    ) {

        return interviewRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        interviewId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found"));
    }

    private OfferLetter getActiveOfferLetter(
            UUID offerLetterId,
            UUID organizationId,
            UUID branchId
    ) {

        return offerLetterRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        offerLetterId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Offer letter not found"));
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

    private Job getActiveJob(
            UUID jobId,
            UUID organizationId,
            UUID branchId
    ) {

        return jobRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        jobId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
    }

    private Department getActiveDepartment(
            UUID departmentId,
            UUID organizationId,
            UUID branchId
    ) {

        return departmentRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        departmentId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
    }

    private Position getActivePosition(
            UUID positionId,
            UUID organizationId,
            UUID branchId
    ) {

        return positionRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        positionId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Position not found"));
    }

    private JobPostingResponseDTO buildJobPostingResponse(JobPosting jobPosting) {

        Job job = jobPosting.getJobId() == null
                ? null
                : jobRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        jobPosting.getJobId(),
                        jobPosting.getOrganizationId(),
                        jobPosting.getBranchId()
                )
                .orElse(null);

        Department department = jobPosting.getDepartmentId() == null
                ? null
                : departmentRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        jobPosting.getDepartmentId(),
                        jobPosting.getOrganizationId(),
                        jobPosting.getBranchId()
                )
                .orElse(null);

        Position position = jobPosting.getPositionId() == null
                ? null
                : positionRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        jobPosting.getPositionId(),
                        jobPosting.getOrganizationId(),
                        jobPosting.getBranchId()
                )
                .orElse(null);

        return RecruitmentMapper.toJobPostingResponse(
                jobPosting,
                job,
                department,
                position
        );
    }

    private ApplicationResponseDTO buildApplicationResponse(Application application) {

        Candidate candidate = application.getCandidateId() == null
                ? null
                : candidateRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        application.getCandidateId(),
                        application.getOrganizationId(),
                        application.getBranchId()
                )
                .orElse(null);

        JobPosting jobPosting = application.getJobPostingId() == null
                ? null
                : jobPostingRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        application.getJobPostingId(),
                        application.getOrganizationId(),
                        application.getBranchId()
                )
                .orElse(null);

        return RecruitmentMapper.toApplicationResponse(
                application,
                candidate,
                jobPosting
        );
    }

    @Override
    public RecruitmentDashboardResponseDTO getDashboard(
            UUID organizationId,
            UUID branchId
    ) {

        return RecruitmentDashboardResponseDTO.builder()

                .totalCandidates(
                        candidateRepository
                                .countByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                        organizationId,
                                        branchId
                                )
                )

                .totalJobPostings(
                        jobPostingRepository
                                .countByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                        organizationId,
                                        branchId
                                )
                )

                .totalApplications(
                        applicationRepository
                                .countByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                        organizationId,
                                        branchId
                                )
                )

                .screeningApplications(
                        applicationRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        Application.ApplicationStatus.SCREENING
                                )
                )

                .interviewApplications(
                        applicationRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        Application.ApplicationStatus.INTERVIEW
                                )
                )

                .offeredApplications(
                        applicationRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        Application.ApplicationStatus.OFFERED
                                )
                )

                .hiredApplications(
                        applicationRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        Application.ApplicationStatus.HIRED
                                )
                )

                .rejectedApplications(
                        applicationRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        Application.ApplicationStatus.REJECTED
                                )
                )

                .totalInterviews(
                        interviewRepository
                                .countByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                        organizationId,
                                        branchId
                                )
                )

                .totalOffers(
                        offerLetterRepository
                                .countByOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                        organizationId,
                                        branchId
                                )
                )

                .acceptedOffers(
                        offerLetterRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        OfferLetter.OfferStatus.ACCEPTED
                                )
                )

                .declinedOffers(
                        offerLetterRepository
                                .countByOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                        organizationId,
                                        branchId,
                                        OfferLetter.OfferStatus.DECLINED
                                )
                )

                .build();
    }

    @Override
    public ApplicationResponseDTO updateApplicationStatus(
            UUID applicationId,
            UUID organizationId,
            UUID branchId,
            ApplicationStatusUpdateRequestDTO dto
    ) {

        UUID currentUserId =
                currentUserServiceInterface
                        .getCurrentUserId();
        Application application =
                applicationRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                applicationId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Application not found"
                                )
                        );


        Application.ApplicationStatus currentStatus =
                application.getStatus();

        Application.ApplicationStatus newStatus =
                dto.getStatus();

        if (currentStatus == Application.ApplicationStatus.APPLIED
                && newStatus != Application.ApplicationStatus.SCREENING) {

            throw new InvalidRequestException(
                    "APPLIED can only move to SCREENING"
            );
        }

        if (currentStatus == Application.ApplicationStatus.SCREENING
                && newStatus != Application.ApplicationStatus.INTERVIEW
                && newStatus != Application.ApplicationStatus.REJECTED) {

            throw new InvalidRequestException(
                    "SCREENING can only move to INTERVIEW or REJECTED"
            );
        }
        if (currentStatus == Application.ApplicationStatus.INTERVIEW
                && (newStatus == Application.ApplicationStatus.SELECTED
                || newStatus == Application.ApplicationStatus.REJECTED)) {

            List<Interview> interviews =
                    interviewRepository
                            .findByApplicationIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                    applicationId,
                                    organizationId,
                                    branchId
                            );

            if (interviews.isEmpty()) {

                throw new InvalidRequestException(
                        "No interview found for this application"
                );
            }

            boolean feedbackSubmitted =
                    interviews.stream()
                            .anyMatch(interview ->
                                    interview.getFeedback() != null
                                            && !interview.getFeedback().isBlank()
                            );

            if (!feedbackSubmitted) {

                throw new InvalidRequestException(
                        "Interview feedback must be submitted before candidate can be selected or rejected"
                );
            }
        }

        if (currentStatus == Application.ApplicationStatus.SELECTED
                && newStatus != Application.ApplicationStatus.OFFERED) {

            throw new InvalidRequestException(
                    "SELECTED can only move to OFFERED"
            );
        }

        if (currentStatus == Application.ApplicationStatus.OFFERED
                && newStatus != Application.ApplicationStatus.HIRED
                && newStatus != Application.ApplicationStatus.REJECTED) {

            throw new InvalidRequestException(
                    "OFFERED can only move to HIRED or REJECTED"
            );
        }

        application.setStatus(dto.getStatus());

        application.setModifiedBy(currentUserId);

        application.setModifiedAt(LocalDateTime.now());

        applicationRepository.save(application);

        Candidate candidate =
                candidateRepository
                        .findByReferenceIdAndDeletedAtIsNull(
                                application.getCandidateId()
                        )
                        .orElse(null);

        JobPosting jobPosting =
                jobPostingRepository
                        .findByReferenceIdAndDeletedAtIsNull(
                                application.getJobPostingId()
                        )
                        .orElse(null);

        return RecruitmentMapper.toApplicationResponse(
                application,
                candidate,
                jobPosting
        );
    }
    private void sendOfferLetterEmail(
            OfferLetter offerLetter
    ) {

        Application application =
                getActiveApplication(
                        offerLetter.getApplicationId(),
                        offerLetter.getOrganizationId(),
                        offerLetter.getBranchId()
                );

        Candidate candidate =
                candidateRepository
                        .findByReferenceIdAndDeletedAtIsNull(
                                application.getCandidateId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Candidate not found"
                                )
                        );

        Position position =
                positionRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                offerLetter.getOfferedPositionId(),
                                offerLetter.getOrganizationId(),
                                offerLetter.getBranchId()
                        )
                        .orElse(null);

        String positionTitle =
                position != null
                        ? position.getPositionTitle()
                        : "N/A";
        String acceptUrl =
                "http://localhost:8082/api/public/offers/"
                        + offerLetter.getReferenceId()
                        + "/accept";

        String declineUrl =
                "http://localhost:8082/api/public/offers/"
                        + offerLetter.getReferenceId()
                        + "/decline";

        emailServiceInterface.sendEmail(
                candidate.getEmail(),
                "Offer Letter - HRMS",
                """
                Dear %s,
    
                Congratulations!
    
                We are pleased to offer you the position of %s.
    
                Offered Salary: %s
    
                Please review the offer and choose one of the options below.
    
                ACCEPT OFFER:
                %s
    
                DECLINE OFFER:
                %s
    
                Regards,
                HR Team
                """.formatted(
                        candidate.getFirstName(),
                        positionTitle,
                        offerLetter.getOfferedSalary(),
                        acceptUrl,
                        declineUrl
                )
        );
    }

    @Override
    public OfferLetterResponseDTO acceptOfferLetter(
            UUID offerLetterId
    ) {

        OfferLetter offerLetter =
                offerLetterRepository
                        .findByReferenceIdAndDeletedAtIsNull(
                                offerLetterId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Offer letter not found"
                                )
                        );

        if (offerLetter.getStatus() ==
                OfferLetter.OfferStatus.ACCEPTED) {

            throw new InvalidRequestException(
                    "Offer already accepted"
            );
        }

        if (offerLetter.getStatus() ==
                OfferLetter.OfferStatus.DECLINED) {

            throw new InvalidRequestException(
                    "Offer already declined"
            );
        }

        offerLetter.setStatus(
                OfferLetter.OfferStatus.ACCEPTED
        );

        offerLetter.setModifiedAt(
                LocalDateTime.now()
        );

        offerLetter.setModifiedBy(
                UUID.fromString(
                        "00000000-0000-0000-0000-000000000000"
                )
        );

        OfferLetter savedOfferLetter =
                offerLetterRepository.save(
                        offerLetter
                );

        Application application =
                getActiveApplication(
                        savedOfferLetter.getApplicationId(),
                        savedOfferLetter.getOrganizationId(),
                        savedOfferLetter.getBranchId()
                );

        Candidate candidate =
                candidateRepository
                        .findByReferenceIdAndDeletedAtIsNull(
                                application.getCandidateId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Candidate not found"
                                )
                        );

        application.setStatus(
                Application.ApplicationStatus.HIRED
        );

        application.setModifiedAt(
                LocalDateTime.now()
        );

        application.setModifiedBy(
                UUID.fromString(
                        "00000000-0000-0000-0000-000000000000"
                )
        );

        applicationRepository.save(application);


        sendOnboardingInitiatedEmail(
                candidate.getEmail(),
                candidate.getFirstName()
        );


        Position position =
                positionRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                savedOfferLetter.getOfferedPositionId(),
                                savedOfferLetter.getOrganizationId(),
                                savedOfferLetter.getBranchId()
                        )
                        .orElse(null);

        return RecruitmentMapper.toOfferLetterResponse(
                savedOfferLetter,
                position
        );
    }

    @Override
    public OfferLetterResponseDTO declineOfferLetter(
            UUID offerLetterId
    ) {

        OfferLetter offerLetter =
                offerLetterRepository
                        .findByReferenceIdAndDeletedAtIsNull(
                                offerLetterId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Offer letter not found"
                                )
                        );

        if (offerLetter.getStatus() ==
                OfferLetter.OfferStatus.DECLINED) {

            throw new InvalidRequestException(
                    "Offer already declined"
            );
        }

        if (offerLetter.getStatus() ==
                OfferLetter.OfferStatus.ACCEPTED) {

            throw new InvalidRequestException(
                    "Offer already accepted"
            );
        }

        offerLetter.setStatus(
                OfferLetter.OfferStatus.DECLINED
        );
        offerLetter.setModifiedAt(
                LocalDateTime.now()
        );

        offerLetter.setModifiedBy(
                UUID.fromString(
                        "00000000-0000-0000-0000-000000000000"
                )
        );

        OfferLetter savedOfferLetter =
                offerLetterRepository.save(
                        offerLetter
                );

        Application application =
                getActiveApplication(
                        savedOfferLetter.getApplicationId(),
                        savedOfferLetter.getOrganizationId(),
                        savedOfferLetter.getBranchId()
                );

        application.setStatus(
                Application.ApplicationStatus.REJECTED
        );

        application.setModifiedAt(
                LocalDateTime.now()
        );

        application.setModifiedBy(
                UUID.fromString(
                        "00000000-0000-0000-0000-000000000000"
                )
        );

        applicationRepository.save(application);

        Position position =
                positionRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                savedOfferLetter.getOfferedPositionId(),
                                savedOfferLetter.getOrganizationId(),
                                savedOfferLetter.getBranchId()
                        )
                        .orElse(null);

        return RecruitmentMapper.toOfferLetterResponse(
                savedOfferLetter,
                position
        );
    }

    private void sendOnboardingInitiatedEmail(
            String email,
            String candidateName
    ) {

        emailServiceInterface.sendEmail(
                email,
                "Onboarding Process Initiated",
                """
                Dear %s,
    
                Congratulations on accepting the offer.
    
                Your onboarding process has now been initiated.
    
                Please contact HR and complete the required onboarding activities.
    
                Regards,
                HR Team
                """.formatted(candidateName)
        );
    }
}
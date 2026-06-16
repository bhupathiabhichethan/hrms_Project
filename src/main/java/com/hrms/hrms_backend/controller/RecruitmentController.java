package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.service.interfaces.RecruitmentServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/recruitment")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('HR','ADMIN')")
public class RecruitmentController {

    private final RecruitmentServiceInterface recruitmentServiceInterface;

    @PostMapping("/candidates")
    public List<CandidateResponseDTO> createCandidates(
            @RequestBody List<CandidateCreateRequestDTO> requestDTOs
    ) {
        return recruitmentServiceInterface.createCandidates(requestDTOs);
    }

    @GetMapping("/candidates")
    public List<CandidateResponseDTO> getCandidates(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return recruitmentServiceInterface.getCandidates(
                organizationId,
                branchId
        );
    }

    @PostMapping("/job-postings")
    public List<JobPostingResponseDTO> createJobPostings(
            @RequestBody List<JobPostingCreateRequestDTO> requestDTOs
    ) {
        return recruitmentServiceInterface.createJobPostings(requestDTOs);
    }

    @GetMapping("/job-postings")
    public List<JobPostingResponseDTO> getJobPostings(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return recruitmentServiceInterface.getJobPostings(
                organizationId,
                branchId
        );
    }

    @PostMapping("/applications")
    public List<ApplicationResponseDTO> applyForJobs(
            @RequestBody List<ApplicationCreateRequestDTO> requestDTOs
    ) {
        return recruitmentServiceInterface.applyForJobs(requestDTOs);
    }

    @GetMapping("/applications/candidate/{candidateId}")
    public List<ApplicationResponseDTO> getApplicationsByCandidate(
            @PathVariable UUID candidateId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return recruitmentServiceInterface.getApplicationsByCandidate(
                candidateId,
                organizationId,
                branchId
        );
    }

    @GetMapping("/applications/job-posting/{jobPostingId}")
    public List<ApplicationResponseDTO> getApplicationsByJobPosting(
            @PathVariable UUID jobPostingId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return recruitmentServiceInterface.getApplicationsByJobPosting(
                jobPostingId,
                organizationId,
                branchId
        );
    }

    @PostMapping("/interviews")
    public List<InterviewResponseDTO> scheduleInterviews(
            @RequestBody List<InterviewScheduleRequestDTO> requestDTOs
    ) {
        return recruitmentServiceInterface.scheduleInterviews(requestDTOs);
    }

    @PutMapping("/interviews/{interviewId}/feedback")
    public InterviewResponseDTO submitInterviewFeedback(
            @PathVariable UUID interviewId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody InterviewFeedbackRequestDTO requestDTO
    ) {
        return recruitmentServiceInterface.submitInterviewFeedback(
                interviewId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @GetMapping("/interviews/application/{applicationId}")
    public List<InterviewResponseDTO> getInterviewsByApplication(
            @PathVariable UUID applicationId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return recruitmentServiceInterface.getInterviewsByApplication(
                applicationId,
                organizationId,
                branchId
        );
    }

    @PostMapping("/offer-letters")
    public List<OfferLetterResponseDTO> createOfferLetters(
            @RequestBody List<OfferLetterCreateRequestDTO> requestDTOs
    ) {
        return recruitmentServiceInterface.createOfferLetters(requestDTOs);
    }

    @PutMapping("/offer-letters/{offerLetterId}/status")
    public OfferLetterResponseDTO updateOfferStatus(
            @PathVariable UUID offerLetterId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody OfferStatusUpdateRequestDTO requestDTO
    ) {
        return recruitmentServiceInterface.updateOfferStatus(
                offerLetterId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @GetMapping("/offer-letters/application/{applicationId}")
    public OfferLetterResponseDTO getOfferByApplication(
            @PathVariable UUID applicationId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return recruitmentServiceInterface.getOfferByApplication(
                applicationId,
                organizationId,
                branchId
        );
    }

    @GetMapping("/dashboard")
    public RecruitmentDashboardResponseDTO getDashboard(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {

        return recruitmentServiceInterface.getDashboard(
                organizationId,
                branchId
        );
    }

    @PutMapping("/applications/{applicationId}/status")
    public ApplicationResponseDTO updateApplicationStatus(
            @PathVariable UUID applicationId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody ApplicationStatusUpdateRequestDTO dto
    ) {

        return recruitmentServiceInterface
                .updateApplicationStatus(
                        applicationId,
                        organizationId,
                        branchId,
                        dto
                );
    }
    @GetMapping("/offer-letters/{offerLetterId}/accept")
    public String acceptOfferLetter(
            @PathVariable UUID offerLetterId
    ) {

        recruitmentServiceInterface
                .acceptOfferLetter(
                        offerLetterId
                );

        return """
            Congratulations!

            Your offer has been accepted successfully.

            Welcome to the organization.
            """;
    }
    @GetMapping("/offer-letters/{offerLetterId}/decline")
    public String declineOfferLetter(
            @PathVariable UUID offerLetterId
    ) {

        recruitmentServiceInterface
                .declineOfferLetter(
                        offerLetterId
                );

        return """
            Your offer has been declined successfully.

            Thank you for your interest.
            """;
    }
}
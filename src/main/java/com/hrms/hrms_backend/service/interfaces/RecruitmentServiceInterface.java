package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;

import java.util.List;
import java.util.UUID;

public interface RecruitmentServiceInterface {

    List<CandidateResponseDTO> createCandidates(
            List<CandidateCreateRequestDTO> requestDTOs
    );

    List<CandidateResponseDTO> getCandidates(
            UUID organizationId,
            UUID branchId
    );

    List<JobPostingResponseDTO> createJobPostings(
            List<JobPostingCreateRequestDTO> requestDTOs
    );

    List<JobPostingResponseDTO> getJobPostings(
            UUID organizationId,
            UUID branchId
    );

    List<ApplicationResponseDTO> applyForJobs(
            List<ApplicationCreateRequestDTO> requestDTOs
    );

    List<ApplicationResponseDTO> getApplicationsByCandidate(
            UUID candidateId,
            UUID organizationId,
            UUID branchId
    );

    List<ApplicationResponseDTO> getApplicationsByJobPosting(
            UUID jobPostingId,
            UUID organizationId,
            UUID branchId
    );

    List<InterviewResponseDTO> scheduleInterviews(
            List<InterviewScheduleRequestDTO> requestDTOs
    );

    InterviewResponseDTO submitInterviewFeedback(
            UUID interviewId,
            UUID organizationId,
            UUID branchId,
            InterviewFeedbackRequestDTO requestDTO
    );

    List<InterviewResponseDTO> getInterviewsByApplication(
            UUID applicationId,
            UUID organizationId,
            UUID branchId
    );

    List<OfferLetterResponseDTO> createOfferLetters(
            List<OfferLetterCreateRequestDTO> requestDTOs
    );

    OfferLetterResponseDTO updateOfferStatus(
            UUID offerLetterId,
            UUID organizationId,
            UUID branchId,
            OfferStatusUpdateRequestDTO requestDTO
    );

    OfferLetterResponseDTO getOfferByApplication(
            UUID applicationId,
            UUID organizationId,
            UUID branchId
    );

    RecruitmentDashboardResponseDTO getDashboard(
            UUID organizationId,
            UUID branchId
    );

    ApplicationResponseDTO updateApplicationStatus(
            UUID applicationId,
            UUID organizationId,
            UUID branchId,
            ApplicationStatusUpdateRequestDTO dto
    );

    OfferLetterResponseDTO acceptOfferLetter(
            UUID offerLetterId
    );

    OfferLetterResponseDTO declineOfferLetter(
            UUID offerLetterId
    );
}
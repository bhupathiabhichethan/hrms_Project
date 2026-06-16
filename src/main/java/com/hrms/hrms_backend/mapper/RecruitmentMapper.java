package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.entity.*;

public class RecruitmentMapper {

    public static Candidate toCandidateEntity(CandidateCreateRequestDTO dto) {
        return Candidate.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .totalExperience(dto.getTotalExperience())
                .currentCompany(dto.getCurrentCompany())
                .resumePath(dto.getResumePath())
                .source(dto.getSource())
//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static CandidateResponseDTO toCandidateResponse(Candidate candidate) {
        return CandidateResponseDTO.builder()
                .referenceId(candidate.getReferenceId())
                .organizationId(candidate.getOrganizationId())
                .branchId(candidate.getBranchId())
                .firstName(candidate.getFirstName())
                .lastName(candidate.getLastName())
                .email(candidate.getEmail())
                .phone(candidate.getPhone())
                .totalExperience(candidate.getTotalExperience())
                .currentCompany(candidate.getCurrentCompany())
                .resumePath(candidate.getResumePath())
                .source(candidate.getSource())
                .createdAt(candidate.getCreatedAt())
                .createdBy(candidate.getCreatedBy())
                .modifiedAt(candidate.getModifiedAt())
                .modifiedBy(candidate.getModifiedBy())
                .build();
    }

    public static JobPosting toJobPostingEntity(JobPostingCreateRequestDTO dto) {
        return JobPosting.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .jobId(dto.getJobId())
                .departmentId(dto.getDepartmentId())
                .positionId(dto.getPositionId())
                .title(dto.getTitle())
                .description(dto.getDescription())
                .openings(dto.getOpenings())
                .employmentType(dto.getEmploymentType())
                .salaryMin(dto.getSalaryMin())
                .salaryMax(dto.getSalaryMax())
                .closingDate(dto.getClosingDate())
//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static JobPostingResponseDTO toJobPostingResponse(
            JobPosting jobPosting,
            Job job,
            Department department,
            Position position
    ) {
        return JobPostingResponseDTO.builder()
                .referenceId(jobPosting.getReferenceId())
                .organizationId(jobPosting.getOrganizationId())
                .branchId(jobPosting.getBranchId())
                .jobId(jobPosting.getJobId())
                .jobTitle(job != null ? job.getJobTitle() : null)
                .departmentId(jobPosting.getDepartmentId())
                .departmentName(department != null ? department.getDepartmentName() : null)
                .positionId(jobPosting.getPositionId())
                .positionTitle(position != null ? position.getPositionTitle() : null)
                .title(jobPosting.getTitle())
                .description(jobPosting.getDescription())
                .openings(jobPosting.getOpenings())
                .employmentType(jobPosting.getEmploymentType())
                .salaryMin(jobPosting.getSalaryMin())
                .salaryMax(jobPosting.getSalaryMax())
                .closingDate(jobPosting.getClosingDate())
                .createdAt(jobPosting.getCreatedAt())
                .createdBy(jobPosting.getCreatedBy())
                .modifiedAt(jobPosting.getModifiedAt())
                .modifiedBy(jobPosting.getModifiedBy())
                .build();
    }

    public static Application toApplicationEntity(
            ApplicationCreateRequestDTO dto,
            Candidate candidate,
            JobPosting jobPosting
    ) {
        return Application.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .candidateId(candidate.getReferenceId())
                .jobPostingId(jobPosting.getReferenceId())
                .status(Application.ApplicationStatus.APPLIED)
                .remarks(dto.getRemarks())
//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static ApplicationResponseDTO toApplicationResponse(
            Application application,
            Candidate candidate,
            JobPosting jobPosting
    ) {
        return ApplicationResponseDTO.builder()
                .referenceId(application.getReferenceId())
                .organizationId(application.getOrganizationId())
                .branchId(application.getBranchId())
                .candidateId(application.getCandidateId())
                .candidateName(candidate != null ? getCandidateFullName(candidate) : null)
                .jobPostingId(application.getJobPostingId())
                .jobPostingTitle(jobPosting != null ? jobPosting.getTitle() : null)
                .status(application.getStatus())
                .appliedDate(application.getAppliedDate())
                .remarks(application.getRemarks())
                .createdAt(application.getCreatedAt())
                .createdBy(application.getCreatedBy())
                .modifiedAt(application.getModifiedAt())
                .modifiedBy(application.getModifiedBy())
                .build();
    }

    public static Interview toInterviewEntity(
            InterviewScheduleRequestDTO dto,
            Application application,
            Employee interviewer
    ) {
        return Interview.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .applicationId(application.getReferenceId())
                .roundNo(dto.getRoundNo())
                .interviewType(dto.getInterviewType())
                .interviewerEmployeeId(interviewer.getReferenceId())
                .interviewDate(dto.getInterviewDate())
                .locationOrLink(dto.getLocationOrLink())
//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static InterviewResponseDTO toInterviewResponse(
            Interview interview,
            Employee interviewer
    ) {
        return InterviewResponseDTO.builder()
                .referenceId(interview.getReferenceId())
                .organizationId(interview.getOrganizationId())
                .branchId(interview.getBranchId())
                .applicationId(interview.getApplicationId())
                .roundNo(interview.getRoundNo())
                .interviewType(interview.getInterviewType())
                .interviewerEmployeeId(interview.getInterviewerEmployeeId())
                .interviewerName(interviewer != null ? getEmployeeFullName(interviewer) : null)
                .interviewDate(interview.getInterviewDate())
                .locationOrLink(interview.getLocationOrLink())
                .feedback(interview.getFeedback())
                .rating(interview.getRating())
                .createdAt(interview.getCreatedAt())
                .createdBy(interview.getCreatedBy())
                .modifiedAt(interview.getModifiedAt())
                .modifiedBy(interview.getModifiedBy())
                .build();
    }

    public static OfferLetter toOfferLetterEntity(
            OfferLetterCreateRequestDTO dto,
            Application application,
            Position position
    ) {
        return OfferLetter.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .applicationId(application.getReferenceId())
                .offeredPositionId(position.getReferenceId())
                .offeredSalary(dto.getOfferedSalary())
                .filePath(dto.getFilePath())
                .issueDate(dto.getIssueDate())
                .expiryDate(dto.getExpiryDate())
                .status(OfferLetter.OfferStatus.DRAFT)
                .remarks(dto.getRemarks())
//                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static OfferLetterResponseDTO toOfferLetterResponse(
            OfferLetter offerLetter,
            Position position
    ) {
        return OfferLetterResponseDTO.builder()
                .referenceId(offerLetter.getReferenceId())
                .organizationId(offerLetter.getOrganizationId())
                .branchId(offerLetter.getBranchId())
                .applicationId(offerLetter.getApplicationId())
                .offeredPositionId(offerLetter.getOfferedPositionId())
                .positionTitle(position != null ? position.getPositionTitle() : null)
                .offeredSalary(offerLetter.getOfferedSalary())
                .filePath(offerLetter.getFilePath())
                .issueDate(offerLetter.getIssueDate())
                .expiryDate(offerLetter.getExpiryDate())
                .status(offerLetter.getStatus())
                .remarks(offerLetter.getRemarks())
                .createdAt(offerLetter.getCreatedAt())
                .createdBy(offerLetter.getCreatedBy())
                .modifiedAt(offerLetter.getModifiedAt())
                .modifiedBy(offerLetter.getModifiedBy())
                .build();
    }

    private static String getCandidateFullName(Candidate candidate) {
        return candidate.getLastName() == null
                ? candidate.getFirstName()
                : candidate.getFirstName() + " " + candidate.getLastName();
    }

    private static String getEmployeeFullName(Employee employee) {
        return employee.getLastName() == null
                ? employee.getFirstName()
                : employee.getFirstName() + " " + employee.getLastName();
    }
}
package com.hrms.hrms_backend.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecruitmentDashboardResponseDTO {

    private Long totalCandidates;

    private Long totalJobPostings;

    private Long activeJobPostings;

    private Long totalApplications;

    private Long screeningApplications;

    private Long interviewApplications;

    private Long offeredApplications;

    private Long hiredApplications;

    private Long rejectedApplications;

    private Long totalInterviews;

    private Long totalOffers;

    private Long acceptedOffers;

    private Long declinedOffers;
}
package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.JobPosting;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobPostingCreateRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private UUID jobId;

    private UUID departmentId;

    private UUID positionId;

    private String title;

    private String description;

    private Integer openings;

    private JobPosting.EmploymentType employmentType;

    private BigDecimal salaryMin;

    private BigDecimal salaryMax;

    private LocalDate closingDate;

//    private UUID createdBy;
}
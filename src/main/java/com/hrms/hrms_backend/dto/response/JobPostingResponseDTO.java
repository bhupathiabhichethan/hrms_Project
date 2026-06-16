package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.JobPosting;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobPostingResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private UUID jobId;

    private String jobTitle;

    private UUID departmentId;

    private String departmentName;

    private UUID positionId;

    private String positionTitle;

    private String title;

    private String description;

    private Integer openings;

    private JobPosting.EmploymentType employmentType;

    private BigDecimal salaryMin;

    private BigDecimal salaryMax;

    private LocalDate closingDate;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private UUID createdBy;

    private UUID modifiedBy;
}
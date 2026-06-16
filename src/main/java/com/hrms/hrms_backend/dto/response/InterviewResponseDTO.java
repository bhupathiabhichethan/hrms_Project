package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.Interview;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewResponseDTO {

    private UUID referenceId;

    private UUID organizationId;

    private UUID branchId;

    private UUID applicationId;

    private Integer roundNo;

    private Interview.InterviewType interviewType;

    private UUID interviewerEmployeeId;

    private String interviewerName;

    private LocalDateTime interviewDate;

    private String locationOrLink;

    private String feedback;

    private BigDecimal rating;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private UUID createdBy;

    private UUID modifiedBy;
}
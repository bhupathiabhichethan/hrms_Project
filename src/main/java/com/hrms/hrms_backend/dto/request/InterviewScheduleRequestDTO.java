package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.Interview;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewScheduleRequestDTO {

    private UUID organizationId;

    private UUID branchId;

    private UUID applicationId;

    private Integer roundNo;

    private Interview.InterviewType interviewType;

    private UUID interviewerEmployeeId;

    private LocalDateTime interviewDate;

    private String locationOrLink;

//    private UUID createdBy;
}
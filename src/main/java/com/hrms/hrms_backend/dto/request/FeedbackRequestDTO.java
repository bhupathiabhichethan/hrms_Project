package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.Feedback;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedbackRequestDTO {

    private UUID organizationId;
    private UUID branchId;

    private UUID employeeId;
    private UUID givenByEmployeeId;

    private String feedbackText;
    private Feedback.FeedbackType feedbackType;

//    private UUID createdBy;
}
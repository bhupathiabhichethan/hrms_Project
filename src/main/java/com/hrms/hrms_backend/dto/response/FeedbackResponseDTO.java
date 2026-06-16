package com.hrms.hrms_backend.dto.response;

import com.hrms.hrms_backend.entity.Feedback;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedbackResponseDTO {

    private UUID referenceId;

    private UUID organizationId;
    private UUID branchId;

    private UUID employeeId;
    private String employeeName;

    private UUID givenByEmployeeId;
    private String givenByEmployeeName;

    private String feedbackText;
    private Feedback.FeedbackType feedbackType;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    private UUID createdBy;

    private UUID modifiedBy;
}
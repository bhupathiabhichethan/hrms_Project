package com.hrms.hrms_backend.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ManagerLeaveReviewRequestDTO {

    private String reviewerComments;
}
//manager id comes from the JWT not from the user directly

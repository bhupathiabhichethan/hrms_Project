package com.hrms.hrms_backend.dto.request;

import com.hrms.hrms_backend.entity.Application;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationStatusUpdateRequestDTO {

    private Application.ApplicationStatus status;

//    private UUID modifiedBy;
}
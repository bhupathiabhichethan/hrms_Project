package com.hrms.hrms_backend.dto.response;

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
public class GoalResponseDTO {

    private UUID referenceId;

    private UUID organizationId;
    private UUID branchId;

    private UUID employeeId;
    private String employeeName;

    private UUID reviewCycleId;
    private String reviewCycleName;

    private String goalType;

    private String title;
    private String description;

    private BigDecimal targetValue;
    private BigDecimal achievedValue;
    private BigDecimal weight;

    private LocalDate dueDate;

    private String status;

    private BigDecimal completionPercent;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    private UUID createdBy;

    private UUID modifiedBy;
}
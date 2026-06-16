package com.hrms.hrms_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoalRequestDTO {

    private UUID organizationId;
    private UUID branchId;

    @NotNull(message = "Employee ID is required")
    private UUID employeeId;
    @NotNull(message = "Review Cycle ID is required")
    private UUID reviewCycleId;

    private String goalType;

    @NotBlank(message = "Goal title is required")
    private String title;
    private String description;

    private BigDecimal targetValue;
    private BigDecimal achievedValue;
    private BigDecimal weight;

    private LocalDate dueDate;

    private String status;

    private BigDecimal completionPercent;

//    private UUID createdBy;
}
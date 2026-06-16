package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.entity.*;

import java.time.LocalDateTime;

public class OnboardingMapper {

    private OnboardingMapper() {
    }

    public static Onboarding toOnboardingEntity(
            OnboardingCreateRequestDTO dto
    ) {
        return Onboarding.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .applicationId(dto.getApplicationId())
//                .employeeId(dto.getEmployeeId())
                .joiningDate(dto.getJoiningDate())
                .orientationDate(dto.getOrientationDate())
                .buddyEmployeeId(dto.getBuddyEmployeeId())
                .status(dto.getStatus())
                .createdAt(LocalDateTime.now())
                .build();
    }

    public static OnboardingResponseDTO toOnboardingResponse(
            Onboarding onboarding,
            Application application,
            Employee employee,
            Employee buddyEmployee
    ) {
        return OnboardingResponseDTO.builder()
                .referenceId(onboarding.getReferenceId())
                .organizationId(onboarding.getOrganizationId())
                .branchId(onboarding.getBranchId())
                .applicationId(onboarding.getApplicationId())
                .employeeId(onboarding.getEmployeeId())
                .employeeName(employee != null ? getEmployeeFullName(employee) : null)
                .joiningDate(onboarding.getJoiningDate())
                .orientationDate(onboarding.getOrientationDate())
                .buddyEmployeeId(onboarding.getBuddyEmployeeId())
                .buddyEmployeeName(buddyEmployee != null ? getEmployeeFullName(buddyEmployee) : null)
                .status(onboarding.getStatus())
                .createdAt(onboarding.getCreatedAt())
                .createdBy(onboarding.getCreatedBy())
                .modifiedAt(onboarding.getModifiedAt())
                .modifiedBy(onboarding.getModifiedBy())
                .build();
    }

    public static OnboardingTask toOnboardingTaskEntity(
            OnboardingTaskCreateRequestDTO dto,
            Onboarding onboarding,
            Employee assignedEmployee
    ) {
        return OnboardingTask.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .onboardingId(onboarding.getReferenceId())
                .taskName(dto.getTaskName())
                .description(dto.getDescription())
                .assignedToEmployeeId(assignedEmployee != null ? assignedEmployee.getReferenceId() : null)
                .dueDate(dto.getDueDate())
                .status(dto.getStatus())
                .createdAt(LocalDateTime.now())
                .build();
    }

    public static OnboardingTaskResponseDTO toOnboardingTaskResponse(
            OnboardingTask onboardingTask,
            Employee assignedEmployee
    ) {
        return OnboardingTaskResponseDTO.builder()
                .referenceId(onboardingTask.getReferenceId())
                .organizationId(onboardingTask.getOrganizationId())
                .branchId(onboardingTask.getBranchId())
                .onboardingId(onboardingTask.getOnboardingId())
                .taskName(onboardingTask.getTaskName())
                .description(onboardingTask.getDescription())
                .assignedToEmployeeId(onboardingTask.getAssignedToEmployeeId())
                .assignedToEmployeeName(assignedEmployee != null ? getEmployeeFullName(assignedEmployee) : null)
                .dueDate(onboardingTask.getDueDate())
                .status(onboardingTask.getStatus())
                .createdAt(onboardingTask.getCreatedAt())
                .createdBy(onboardingTask.getCreatedBy())
                .modifiedAt(onboardingTask.getModifiedAt())
                .modifiedBy(onboardingTask.getModifiedBy())
                .build();
    }

    private static String getEmployeeFullName(Employee employee) {
        if (employee == null) {
            return null;
        }

        return employee.getLastName() == null
                ? employee.getFirstName()
                : employee.getFirstName() + " " + employee.getLastName();
    }
}
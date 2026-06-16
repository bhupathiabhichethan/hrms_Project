package com.hrms.hrms_backend.mapper;

import com.hrms.hrms_backend.dto.request.NotificationRequestDTO;
import com.hrms.hrms_backend.dto.response.NotificationResponseDTO;
import com.hrms.hrms_backend.entity.Notification;

public class NotificationMapper {

    private NotificationMapper() {
    }

    public static Notification toEntity(NotificationRequestDTO dto) {

        if (dto == null) {
            return null;
        }

        return Notification.builder()
                .organizationId(dto.getOrganizationId())
                .branchId(dto.getBranchId())
                .employeeId(dto.getEmployeeId())
                .title(dto.getTitle())
                .message(dto.getMessage())
                .status(Notification.NotificationStatus.UNREAD)
                .createdBy(dto.getCreatedBy())
                .build();
    }

    public static NotificationResponseDTO toResponse(Notification notification) {

        if (notification == null) {
            return null;
        }

        return NotificationResponseDTO.builder()
                .referenceId(notification.getReferenceId())
                .organizationId(notification.getOrganizationId())
                .branchId(notification.getBranchId())
                .employeeId(notification.getEmployeeId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .status(notification.getStatus())
                .createdAt(notification.getCreatedAt())
                .modifiedAt(notification.getModifiedAt())
                .build();
    }
}
package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.NotificationRequestDTO;
import com.hrms.hrms_backend.dto.response.NotificationDashboardResponseDTO;
import com.hrms.hrms_backend.dto.response.NotificationResponseDTO;
import com.hrms.hrms_backend.entity.Notification;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.NotificationMapper;
import com.hrms.hrms_backend.repository.NotificationRepository;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;
import com.hrms.hrms_backend.service.interfaces.NotificationServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationServiceImplementation implements NotificationServiceInterface {

    private final NotificationRepository notificationRepository;
    private final CurrentUserServiceInterface currentUserServiceInterface;

    @Override
    public NotificationResponseDTO createNotification(NotificationRequestDTO requestDTO) {

        if (requestDTO.getOrganizationId() == null) {
            throw new InvalidRequestException("Organization id is required");
        }

        if (requestDTO.getBranchId() == null) {
            throw new InvalidRequestException("Branch id is required");
        }

        if (requestDTO.getEmployeeId() == null) {
            throw new InvalidRequestException("Employee id is required");
        }

        if (requestDTO.getTitle() == null || requestDTO.getTitle().isBlank()) {
            throw new InvalidRequestException("Notification title is required");
        }

        if (requestDTO.getMessage() == null || requestDTO.getMessage().isBlank()) {
            throw new InvalidRequestException("Notification message is required");
        }

        Notification notification = NotificationMapper.toEntity(requestDTO);

        Notification savedNotification = notificationRepository.save(notification);

        return NotificationMapper.toResponse(savedNotification);
    }

    @Override
    public List<NotificationResponseDTO> getMyNotifications() {

        UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        return notificationRepository
                .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(NotificationMapper::toResponse)
                .toList();
    }

    @Override
    public List<NotificationResponseDTO> getMyUnreadNotifications() {

        UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        return notificationRepository
                .findByEmployeeIdAndOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNullOrderByCreatedAtDesc(
                        employeeId,
                        organizationId,
                        branchId,
                        Notification.NotificationStatus.UNREAD
                )
                .stream()
                .map(NotificationMapper::toResponse)
                .toList();
    }

    @Override
    public NotificationResponseDTO markAsRead(UUID notificationId) {

        UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        Notification notification = notificationRepository
                .findByReferenceIdAndEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        notificationId,
                        employeeId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("Notification not found")
                );

        if (notification.getStatus() == Notification.NotificationStatus.READ) {
            throw new InvalidRequestException("Notification already marked as read");
        }

        notification.setStatus(Notification.NotificationStatus.READ);
        notification.setModifiedAt(LocalDateTime.now());
        notification.setModifiedBy(
                currentUserServiceInterface.getCurrentUserId()
        );
        notification.setModifiedAt(LocalDateTime.now());
        notification.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        Notification updatedNotification = notificationRepository.save(notification);

        return NotificationMapper.toResponse(updatedNotification);
    }



    @Override
    public NotificationResponseDTO deleteNotification(UUID notificationId) {

        UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        Notification notification = notificationRepository
                .findByReferenceIdAndEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        notificationId,
                        employeeId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("Notification not found")
                );

        notification.setDeletedAt(LocalDateTime.now());
        notification.setModifiedAt(LocalDateTime.now());
        notification.setModifiedBy(currentUserServiceInterface.getCurrentUserId());

        Notification deletedNotification = notificationRepository.save(notification);

        return NotificationMapper.toResponse(deletedNotification);
    }

    @Override
    public NotificationDashboardResponseDTO getMyNotificationDashboard() {

        UUID employeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        long totalNotifications =
                notificationRepository
                        .countByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        );

        long unreadNotifications =
                notificationRepository
                        .countByEmployeeIdAndOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId,
                                Notification.NotificationStatus.UNREAD
                        );

        long readNotifications =
                notificationRepository
                        .countByEmployeeIdAndOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId,
                                Notification.NotificationStatus.READ
                        );

        return NotificationDashboardResponseDTO.builder()
                .totalNotifications(totalNotifications)
                .unreadNotifications(unreadNotifications)
                .readNotifications(readNotifications)
                .build();
    }

    @Override
    public void markAllAsRead() {

        UUID employeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        List<Notification> unreadNotifications =
                notificationRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId,
                                Notification.NotificationStatus.UNREAD
                        );

        if (unreadNotifications.isEmpty()) {
            return;
        }

        unreadNotifications.forEach(notification -> {
            notification.setStatus(
                    Notification.NotificationStatus.READ
            );
        });

        notificationRepository.saveAll(unreadNotifications);
    }
}
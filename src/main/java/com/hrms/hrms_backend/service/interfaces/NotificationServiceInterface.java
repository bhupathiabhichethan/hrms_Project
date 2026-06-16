package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.NotificationRequestDTO;
import com.hrms.hrms_backend.dto.response.NotificationDashboardResponseDTO;
import com.hrms.hrms_backend.dto.response.NotificationResponseDTO;

import java.util.List;
import java.util.UUID;


public interface NotificationServiceInterface {

    NotificationResponseDTO createNotification(NotificationRequestDTO requestDTO);

    List<NotificationResponseDTO> getMyNotifications();

    List<NotificationResponseDTO> getMyUnreadNotifications();

    NotificationResponseDTO markAsRead(UUID notificationId);

    void markAllAsRead();

    NotificationResponseDTO deleteNotification(UUID notificationId);

    NotificationDashboardResponseDTO getMyNotificationDashboard();


}
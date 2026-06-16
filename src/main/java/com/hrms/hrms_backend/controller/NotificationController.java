package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.NotificationRequestDTO;
import com.hrms.hrms_backend.dto.response.NotificationDashboardResponseDTO;
import com.hrms.hrms_backend.dto.response.NotificationResponseDTO;
import com.hrms.hrms_backend.service.interfaces.NotificationServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER','HR','ADMIN')")
public class NotificationController {

    private final NotificationServiceInterface notificationServiceInterface;

    @PostMapping
    public NotificationResponseDTO createNotification(
            @RequestBody NotificationRequestDTO requestDTO
    ) {
        return notificationServiceInterface.createNotification(requestDTO);
    }

    @GetMapping("/my-notifications")
    public List<NotificationResponseDTO> getMyNotifications() {
        return notificationServiceInterface.getMyNotifications();
    }

    @GetMapping("/my/unread-notifications")
    public List<NotificationResponseDTO> getMyUnreadNotifications() {
        return notificationServiceInterface.getMyUnreadNotifications();
    }

    @PutMapping("/{notificationId}/read")
    public NotificationResponseDTO markAsRead(@PathVariable UUID notificationId) {
        return notificationServiceInterface.markAsRead(notificationId);
    }

    @DeleteMapping("/{notificationId}")
    public NotificationResponseDTO deleteNotification(
            @PathVariable UUID notificationId
    ) {
        return notificationServiceInterface.deleteNotification(notificationId);
    }
    @GetMapping("/dashboard")
    public NotificationDashboardResponseDTO getDashboard() {

        return notificationServiceInterface
                .getMyNotificationDashboard();
    }
    @PutMapping("/read-all")
    public void markAllAsRead() {

        notificationServiceInterface.markAllAsRead();
    }
}
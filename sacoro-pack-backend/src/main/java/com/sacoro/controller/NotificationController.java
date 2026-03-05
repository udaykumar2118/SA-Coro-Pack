package com.sacoro.controller;

import com.sacoro.dto.ApiResponse;
import com.sacoro.dto.NotificationResponse;
import com.sacoro.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    // GET MY NOTIFICATIONS
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ApiResponse<List<NotificationResponse>> myNotifications() {

        return ApiResponse.<List<NotificationResponse>>builder()
                .success(true)
                .message("Notifications fetched")
                .data(notificationService.myNotifications())
                .build();
    }

    // UNREAD COUNT
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/unread-count")
    public ApiResponse<Long> unreadCount() {

        return ApiResponse.<Long>builder()
                .success(true)
                .message("Unread count")
                .data(notificationService.unreadCount())
                .build();
    }

    // MARK READ
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{id}/read")
    public ApiResponse<Void> markRead(@PathVariable Long id) {

        notificationService.markAsRead(id);

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Marked as read")
                .build();
    }
}
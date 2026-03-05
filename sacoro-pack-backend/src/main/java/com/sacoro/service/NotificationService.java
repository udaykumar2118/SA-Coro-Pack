package com.sacoro.service;

import com.sacoro.dto.NotificationResponse;
import com.sacoro.entity.Notification;

import java.util.List;

public interface NotificationService {

    void notifyLowStock(String materialName);

    List<NotificationResponse> myNotifications();

    long unreadCount();

    void markAsRead(Long notificationId);
}
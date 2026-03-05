package com.sacoro.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationPushService {

    private final SimpMessagingTemplate messagingTemplate;

    // 🔥 global broadcast (optional feature)
    public void pushLowStock(String message) {
        messagingTemplate.convertAndSend("/topic/low-stock", message);
    }
}
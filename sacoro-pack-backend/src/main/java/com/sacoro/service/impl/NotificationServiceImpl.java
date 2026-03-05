package com.sacoro.service.impl;

import com.sacoro.dto.NotificationResponse;
import com.sacoro.entity.Notification;
import com.sacoro.entity.Role;
import com.sacoro.entity.User;
import com.sacoro.repository.NotificationRepository;
import com.sacoro.repository.UserRepository;
import com.sacoro.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    // =========================================================
    // 🔔 LOW STOCK ALERT
    // =========================================================
    @Override
    @Transactional
    public void notifyLowStock(String materialName) {

        List<User> receivers = userRepository.findAll()
                .stream()
                .filter(u -> u.getRole() == Role.ADMIN || u.getRole() == Role.INVENTORY)
                .toList();

        if (receivers.isEmpty()) {
            log.warn("No ADMIN/INVENTORY users found for low stock alert");
            return;
        }

        for (User user : receivers) {

            Notification notification = Notification.builder()
                    .user(user)
                    .title("Low Stock Alert")
                    .message(materialName + " is below minimum stock")
                    .type("LOW_STOCK")
                    .build();

            Notification saved = notificationRepository.save(notification);

            // 🔥 Real-time push
            messagingTemplate.convertAndSend(
                    "/topic/notifications/" + user.getId(),
                    mapToResponse(saved)
            );
        }

        log.info("Low stock notification sent for material: {}", materialName);
    }

    // =========================================================
    // 📥 MY NOTIFICATIONS (FIXED — DTO)
    // =========================================================
    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> myNotifications() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return notificationRepository
                .findByUser_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // =========================================================
    // 🔢 UNREAD COUNT
    // =========================================================
    @Override
    @Transactional(readOnly = true)
    public long unreadCount() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return notificationRepository
                .countByUser_IdAndReadFlagFalse(user.getId());
    }

    // =========================================================
    // ✅ MARK AS READ
    // =========================================================
    @Override
    @Transactional
    public void markAsRead(Long notificationId) {

        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        n.setReadFlag(true);
        notificationRepository.save(n);
    }

    // =========================================================
    // 🔥 ENTITY → DTO
    // =========================================================
    private NotificationResponse mapToResponse(Notification n) {

        return NotificationResponse.builder()
                .id(n.getId())
                .userId(n.getUser().getId())
                .title(n.getTitle())
                .message(n.getMessage())
                .readFlag(n.isReadFlag())
                .type(n.getType())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
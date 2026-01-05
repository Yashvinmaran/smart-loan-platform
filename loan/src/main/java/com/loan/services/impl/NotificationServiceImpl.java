package com.loan.services.impl;

import com.loan.entities.Notification;
import com.loan.entities.User;
import com.loan.repository.NotificationRepository;
import com.loan.repository.UserRepository;
import com.loan.services.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Override
    public Notification createNotification(String userId, String title, String message) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        Notification n = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .build();
        return notificationRepository.save(n);
    }

    @Override
    public List<Notification> getUserNotifications(String userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Override
    public long countUnread(String userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return notificationRepository.countByUserAndReadByUserFalse(user);
    }

    @Override
    public void markAsRead(Long notificationId, String userId) {
        Notification n = notificationRepository.findById(notificationId).orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        if (!n.getUser().getId().equals(userId)) throw new SecurityException("Not authorized");
        n.setReadByUser(true);
        notificationRepository.save(n);
    }
}

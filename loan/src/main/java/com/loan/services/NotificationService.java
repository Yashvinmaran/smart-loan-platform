package com.loan.services;

import com.loan.entities.Notification;
import java.util.List;

public interface NotificationService {
    Notification createNotification(String userId, String title, String message);
    List<Notification> getUserNotifications(String userId);
    long countUnread(String userId);
    void markAsRead(Long notificationId, String userId);
}



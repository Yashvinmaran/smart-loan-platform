package com.loan.controllers;

import com.loan.config.JwtService;
import com.loan.dto.ApiResponse;
import com.loan.entities.Notification;
import com.loan.repository.UserRepository;
import com.loan.services.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER','ADMIN')")
public class NotificationController {
    private final JwtService jwtService;
    private final NotificationService notificationService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<ApiResponse> getNotifications(@RequestHeader("Authorization") String token) {
        String email = jwtService.extractUsername(token.substring(7));
        var user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<Notification> list = notificationService.getUserNotifications(user.getId());
        return ResponseEntity.ok(new ApiResponse("Notifications", true, list));
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<ApiResponse> markRead(@RequestHeader("Authorization") String token, @PathVariable Long id) {
        String email = jwtService.extractUsername(token.substring(7));
        var user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        notificationService.markAsRead(id, user.getId());
        return ResponseEntity.ok(new ApiResponse("Marked as read", true, null));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse> unreadCount(@RequestHeader("Authorization") String token) {
        String email = jwtService.extractUsername(token.substring(7));
        var user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        long count = notificationService.countUnread(user.getId());
        return ResponseEntity.ok(new ApiResponse("Unread count", true, count));
    }
}

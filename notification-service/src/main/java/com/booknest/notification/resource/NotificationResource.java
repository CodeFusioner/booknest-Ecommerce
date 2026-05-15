package com.booknest.notification.resource;

import com.booknest.notification.dto.NotificationDto.*;
import com.booknest.notification.entity.Notification;
import com.booknest.notification.entity.NotificationPreference;
import com.booknest.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * NotificationResource - REST API for Notifications
 *
 * POST   /api/notifications/send           → Send in-app notification
 * POST   /api/notifications/email          → Send email notification
 * GET    /api/notifications/user/{userId}  → Get user's notifications
 * GET    /api/notifications/user/{userId}/unread-count → Badge count
 * PUT    /api/notifications/{id}/read      → Mark as read
 * PUT    /api/notifications/user/{userId}/read-all → Mark all read
 * DELETE /api/notifications/{id}           → Delete notification
 * GET    /api/notifications/all            → All notifications (Admin)
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationResource {

    private final NotificationService notificationService;

    /** Send an in-app notification. Body: {userId, type, message} */
    @PostMapping("/send")
    public ResponseEntity<Notification> send(@RequestHeader(value = "X-User-Role", required = false) String role,
                                             @Valid @RequestBody SendNotificationRequest body) {
        assertSystemOrAdmin(role);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(notificationService.sendNotification(body.getUserId(), body.getType(), body.getMessage()));
    }

    /** Send email. Body: {toEmail, subject, body} */
    @PostMapping("/email")
    public ResponseEntity<Map<String,String>> sendEmail(@RequestHeader(value = "X-User-Role", required = false) String role,
                                                        @Valid @RequestBody SendEmailRequest body) {
        assertSystemOrAdmin(role);
        notificationService.sendEmailAlert(body.getToEmail(), body.getSubject(), body.getBody());
        return ResponseEntity.ok(Map.of("message", "Email sent"));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Notification>> getByUser(@PathVariable Long userId,
                                                        @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                        @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(notificationService.getByUser(userId));
    }

    @GetMapping("/user/{userId}/page")
    public ResponseEntity<Page<Notification>> getByUserPage(@PathVariable Long userId,
                                                            @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                            @RequestHeader(value = "X-User-Role", required = false) String role,
                                                            Pageable pageable) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(notificationService.getByUser(userId, pageable));
    }

    @GetMapping("/user/{userId}/unread-count")
    public ResponseEntity<Map<String, Integer>> getUnreadCount(@PathVariable Long userId,
                                                               @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                               @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(Map.of("count", notificationService.getUnreadCount(userId)));
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<Map<String,String>> markRead(@PathVariable Long notificationId) {
        notificationService.markAsRead(notificationId);
        return ResponseEntity.ok(Map.of("message", "Marked as read"));
    }

    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<Map<String,String>> markAllRead(@PathVariable Long userId,
                                                          @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                          @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        notificationService.markAllRead(userId);
        return ResponseEntity.ok(Map.of("message", "All marked as read"));
    }

    @DeleteMapping("/user/{userId}/read")
    public ResponseEntity<Map<String,String>> deleteRead(@PathVariable Long userId,
                                                         @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                         @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        notificationService.deleteRead(userId);
        return ResponseEntity.ok(Map.of("message", "Read notifications deleted"));
    }

    @DeleteMapping("/{notificationId}")
    public ResponseEntity<Map<String,String>> delete(@PathVariable Long notificationId) {
        notificationService.deleteNotification(notificationId);
        return ResponseEntity.ok(Map.of("message", "Notification deleted"));
    }

    @GetMapping("/all")
    public ResponseEntity<List<Notification>> getAll(@RequestHeader(value = "X-User-Role", required = false) String role) {
        assertAdmin(role);
        return ResponseEntity.ok(notificationService.getAll());
    }

    @GetMapping("/all/page")
    public ResponseEntity<Page<Notification>> getAllPage(@RequestHeader(value = "X-User-Role", required = false) String role,
                                                         Pageable pageable) {
        assertAdmin(role);
        return ResponseEntity.ok(notificationService.getAll(pageable));
    }

    @GetMapping("/user/{userId}/preferences")
    public ResponseEntity<NotificationPreference> getPreferences(@PathVariable Long userId,
                                                                 @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                                 @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(notificationService.getPreferences(userId));
    }

    @PutMapping("/user/{userId}/preferences")
    public ResponseEntity<NotificationPreference> updatePreferences(@PathVariable Long userId,
                                                                    @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                                    @RequestHeader(value = "X-User-Role", required = false) String role,
                                                                    @RequestBody NotificationPreference request) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(notificationService.updatePreferences(userId, request));
    }

    private void assertOwnerOrAdmin(Long userId, String requesterId, String role) {
        if ("ADMIN".equals(role)) return;
        if (requesterId == null || !requesterId.equals(String.valueOf(userId))) {
            throw new RuntimeException("Forbidden: requested user does not match authenticated user.");
        }
    }

    private void assertAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("Forbidden: admin role is required.");
        }
    }

    private void assertSystemOrAdmin(String role) {
        if (role != null && !"ADMIN".equals(role)) {
            throw new RuntimeException("Forbidden: admin role is required.");
        }
    }

}

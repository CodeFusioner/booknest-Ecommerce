package com.booknest.notification.repository;

import com.booknest.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /** All notifications for a user, newest first */
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    Page<Notification> findByUserId(Long userId, Pageable pageable);

    /** Only unread notifications for a user */
    List<Notification> findByUserIdAndIsRead(Long userId, boolean isRead);

    /** Count of unread notifications (for badge) */
    int countByUserIdAndIsRead(Long userId, boolean isRead);

    /** Find by type (e.g. all ORDER_PLACED notifications) */
    List<Notification> findByType(String type);

    void deleteByUserIdAndIsRead(Long userId, boolean isRead);
}

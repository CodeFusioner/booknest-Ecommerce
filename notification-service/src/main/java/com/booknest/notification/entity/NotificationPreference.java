package com.booknest.notification.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "notification_preferences")
@Data
@NoArgsConstructor
public class NotificationPreference {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long preferenceId;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Column(nullable = false)
    private boolean emailEnabled = true;

    @Column(nullable = false)
    private boolean inAppEnabled = true;

    @Column(nullable = false)
    private boolean orderUpdatesEnabled = true;

    @Column(nullable = false)
    private boolean walletUpdatesEnabled = true;

    @Column(nullable = false)
    private boolean promotionalEnabled = false;
}

package com.booknest.notification.service;

import com.booknest.notification.entity.Notification;
import com.booknest.notification.entity.NotificationPreference;
import com.booknest.notification.repository.NotificationPreferenceRepository;
import com.booknest.notification.repository.NotificationRepository;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * =====================================================
 * NotificationService - In-app and email notifications
 * =====================================================
 *
 * Two types of notifications:
 * 1. In-app: stored in the DB, shown in the notification bell
 * 2. Email:  sent via JavaMailSender (SMTP)
 *
 * Other microservices call the /api/notifications/send endpoint
 * (or directly call this service) to trigger notifications.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final NotificationPreferenceRepository preferenceRepository;
    private final JavaMailSender mailSender; // Spring's email sending abstraction

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    @Value("${app.email.from:noreply@booknest.com}")
    private String fromEmail;

    /**
     * Send an in-app notification to a user.
     *
     * @param userId  - recipient
     * @param type    - notification category (e.g. "ORDER_PLACED")
     * @param message - notification text
     */
    public Notification sendNotification(Long userId, String type, String message) {
        NotificationPreference preference = getPreferences(userId);
        if (!preference.isInAppEnabled() || !allowsType(preference, type)) {
            return null;
        }
        Notification n = new Notification();
        n.setUserId(userId);
        n.setType(type);
        n.setMessage(message);
        n.setRead(false);
        return notificationRepository.save(n);
    }

    /**
     * Send an email notification.
     *
     * @param toEmail - recipient email address
     * @param subject - email subject line
     * @param body    - email body text
     */
    public void sendEmailAlert(String toEmail, String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(renderPlainTextTemplate(subject, body), renderHtmlTemplate(subject, body));
            mailSender.send(message);
        } catch (Exception e) {
            // Don't crash the main flow if email fails
            log.warn("Email send failed to {}: {}", toEmail, e.getMessage());
        }
    }

    /** Mark a single notification as read */
    public void markAsRead(Long notificationId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + notificationId));
        n.setRead(true);
        notificationRepository.save(n);
    }

    /** Mark ALL notifications for a user as read */
    public void markAllRead(Long userId) {
        List<Notification> unread = notificationRepository.findByUserIdAndIsRead(userId, false);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }

    public void deleteRead(Long userId) {
        notificationRepository.deleteByUserIdAndIsRead(userId, true);
    }

    /** Get all notifications for a user */
    @Transactional(readOnly = true)
    public List<Notification> getByUser(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public Page<Notification> getByUser(Long userId, Pageable pageable) {
        return notificationRepository.findByUserId(userId, pageable);
    }

    /** Get only unread notifications for a user */
    @Transactional(readOnly = true)
    public List<Notification> getUnread(Long userId) {
        return notificationRepository.findByUserIdAndIsRead(userId, false);
    }

    /** Count of unread notifications (for the bell badge number) */
    @Transactional(readOnly = true)
    public int getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsRead(userId, false);
    }

    /** Delete a notification */
    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }

    /** Get all notifications (Admin) */
    @Transactional(readOnly = true)
    public List<Notification> getAll() {
        return notificationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Notification> getAll(Pageable pageable) {
        return notificationRepository.findAll(pageable);
    }

    public NotificationPreference getPreferences(Long userId) {
        return preferenceRepository.findByUserId(userId).orElseGet(() -> {
            NotificationPreference preference = new NotificationPreference();
            preference.setUserId(userId);
            return preferenceRepository.save(preference);
        });
    }

    public NotificationPreference updatePreferences(Long userId, NotificationPreference request) {
        NotificationPreference preference = getPreferences(userId);
        preference.setEmailEnabled(request.isEmailEnabled());
        preference.setInAppEnabled(request.isInAppEnabled());
        preference.setOrderUpdatesEnabled(request.isOrderUpdatesEnabled());
        preference.setWalletUpdatesEnabled(request.isWalletUpdatesEnabled());
        preference.setPromotionalEnabled(request.isPromotionalEnabled());
        return preferenceRepository.save(preference);
    }

    private boolean allowsType(NotificationPreference preference, String type) {
        if (type == null) return true;
        if (type.startsWith("ORDER") || type.startsWith("PAYMENT")) return preference.isOrderUpdatesEnabled();
        if (type.startsWith("WALLET")) return preference.isWalletUpdatesEnabled();
        if (type.startsWith("PROMO")) return preference.isPromotionalEnabled();
        return true;
    }

    private String renderPlainTextTemplate(String subject, String body) {
        return """
                BookNest

                %s

                %s

                Thank you for shopping with BookNest.
                """.formatted(subject, body);
    }

    private String renderHtmlTemplate(String subject, String body) {
        String safeSubject = escapeHtml(subject);
        String safeBody = renderBodyHtml(body);
        String dashboardUrl = escapeHtml(frontendUrl);

        return """
                <!doctype html>
                <html>
                  <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>%s</title>
                  </head>
                  <body style="margin:0;padding:0;background:#f4f7fb;font-family:Arial,Helvetica,sans-serif;color:#172033;">
                    <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="background:#f4f7fb;padding:32px 12px;">
                      <tr>
                        <td align="center">
                          <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="max-width:640px;background:#ffffff;border-radius:18px;overflow:hidden;border:1px solid #e3eaf4;box-shadow:0 18px 45px rgba(17,24,39,0.08);">
                            <tr>
                              <td style="padding:28px 32px;background:#0f172a;">
                                <table role="presentation" width="100%%" cellspacing="0" cellpadding="0">
                                  <tr>
                                    <td style="vertical-align:middle;">
                                      <div style="display:inline-block;width:46px;height:46px;line-height:46px;text-align:center;border-radius:12px;background:#f6c453;color:#0f172a;font-weight:800;font-size:18px;letter-spacing:0;">BN</div>
                                      <span style="display:inline-block;margin-left:12px;color:#ffffff;font-size:22px;font-weight:800;vertical-align:middle;">BookNest</span>
                                    </td>
                                    <td align="right" style="color:#b6c2d6;font-size:13px;">Online Bookstore</td>
                                  </tr>
                                </table>
                              </td>
                            </tr>
                            <tr>
                              <td style="padding:34px 32px 12px;">
                                <div style="display:inline-block;padding:7px 11px;border-radius:999px;background:#ecfdf5;color:#047857;font-size:12px;font-weight:700;text-transform:uppercase;letter-spacing:.04em;">BookNest Update</div>
                                <h1 style="margin:18px 0 14px;color:#111827;font-size:26px;line-height:1.25;font-weight:800;">%s</h1>
                                <div style="font-size:16px;line-height:1.7;color:#46546a;">%s</div>
                              </td>
                            </tr>
                            <tr>
                              <td style="padding:18px 32px 34px;">
                                <a href="%s" style="display:inline-block;background:#2563eb;color:#ffffff;text-decoration:none;padding:13px 20px;border-radius:10px;font-weight:700;font-size:14px;">Open BookNest</a>
                              </td>
                            </tr>
                            <tr>
                              <td style="padding:24px 32px;background:#f8fafc;border-top:1px solid #e5edf6;">
                                <p style="margin:0 0 8px;color:#64748b;font-size:13px;line-height:1.6;">Thank you for shopping with BookNest. We will keep you posted with order, payment, wallet, and delivery updates.</p>
                                <p style="margin:0;color:#94a3b8;font-size:12px;line-height:1.6;">This is an automated email from BookNest. Please do not reply to this message.</p>
                              </td>
                            </tr>
                          </table>
                        </td>
                      </tr>
                    </table>
                  </body>
                </html>
                """.formatted(safeSubject, safeSubject, safeBody, dashboardUrl);
    }

    private String renderBodyHtml(String body) {
        if (body == null || body.isBlank()) {
            return "<p style=\"margin:0;\">You have a new BookNest update.</p>";
        }
        String[] paragraphs = escapeHtml(body).split("\\R\\R+");
        StringBuilder html = new StringBuilder();
        for (String paragraph : paragraphs) {
            String formatted = paragraph.replaceAll("\\R", "<br>");
            html.append("<p style=\"margin:0 0 14px;\">").append(formatted).append("</p>");
        }
        return html.toString();
    }

    private String escapeHtml(String value) {
        if (value == null) return "";
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}

package com.booknest.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class NotificationDto {
    @Data
    public static class SendNotificationRequest {
        @NotNull private Long userId;
        @NotBlank private String type;
        @NotBlank private String message;
    }

    @Data
    public static class SendEmailRequest {
        @NotBlank private String toEmail;
        @NotBlank private String subject;
        @NotBlank private String body;
        private String templateType;
    }
}

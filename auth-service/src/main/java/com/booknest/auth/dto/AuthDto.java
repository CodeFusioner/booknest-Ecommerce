package com.booknest.auth.dto;

import com.booknest.auth.entity.SavedAddress;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.List;

/**
 * =====================================================
 * DTOs (Data Transfer Objects) for Auth Service
 * =====================================================
 * 
 * DTOs are simple classes used to transfer data between
 * the client (frontend) and the server (backend).
 * 
 * Why use DTOs instead of Entity classes directly?
 * - Security: Don't expose passwordHash to the client
 * - Flexibility: Request and Response can have different fields
 * - Validation: Add validation annotations specific to requests
 */
public class AuthDto {

    // =====================================================
    // REQUEST DTOs (data coming FROM the client)
    // =====================================================

    /**
     * RegisterRequest - Data needed to create a new account
     */
    @Data
    public static class RegisterRequest {
        
        @NotBlank(message = "Full name is required")
        private String fullName;

        @NotBlank(message = "Email is required")
        @Email(message = "Please enter a valid email address")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;

        private Long mobile; // Optional phone number
    }

    /**
     * LoginRequest - Data needed to log into an existing account
     */
    @Data
    public static class LoginRequest {

        @NotBlank(message = "Email is required")
        @Email(message = "Please enter a valid email address")
        private String email;

        @NotBlank(message = "Password is required")
        private String password;
    }

    /**
     * ChangePasswordRequest - Data needed to change password
     */
    @Data
    public static class ChangePasswordRequest {

        @NotBlank(message = "Current password is required")
        private String currentPassword;

        @NotBlank(message = "New password is required")
        @Size(min = 6, message = "New password must be at least 6 characters")
        private String newPassword;
    }

    /**
     * UpdateProfileRequest - Data for updating user profile
     */
    @Data
    public static class UpdateProfileRequest {
        private String fullName;
        private Long mobile;
    }

    @Data
    public static class SavedAddressRequest {
        private String label;
        private String recipientName;
        private String mobileNumber;
        private String flatNumber;
        private String streetAddress;
        private String city;
        private String state;
        private String pincode;
        private String country = "India";
        private boolean defaultAddress;
    }

    // =====================================================
    // RESPONSE DTOs (data sent BACK to the client)
    // =====================================================

    /**
     * AuthResponse - Returned after successful login/register
     * Contains the JWT token and basic user info
     */
    @Data
    public static class AuthResponse {
        private String token;        // JWT token - client stores this and sends it with every request
        private Long userId;
        private String fullName;
        private String email;
        private String role;         // "CUSTOMER" or "ADMIN"

        // Constructor for easy creation
        public AuthResponse(String token, Long userId, String fullName, String email, String role) {
            this.token = token;
            this.userId = userId;
            this.fullName = fullName;
            this.email = email;
            this.role = role;
        }
    }

    /**
     * UserResponse - Safe user data to send to client (no passwordHash!)
     */
    @Data
    public static class UserResponse {
        private Long userId;
        private String fullName;
        private String email;
        private String role;
        private String provider;
        private Long mobile;
        private boolean active;
        private String createdAt;
        private List<SavedAddress> addresses;
    }

    /**
     * ApiResponse - Generic response wrapper for success/error messages
     */
    @Data
    public static class ApiResponse {
        private boolean success;
        private String message;
        private Object data; // Can hold any type of data

        public ApiResponse(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public ApiResponse(boolean success, String message, Object data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }
    }
}

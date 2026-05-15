package com.booknest.auth.service;

import com.booknest.auth.dto.AuthDto.*;
import com.booknest.auth.entity.SavedAddress;
import com.booknest.auth.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

/**
 * =====================================================
 * AuthService Interface - Contract for Auth Operations
 * =====================================================
 * 
 * This interface defines ALL the operations that the Auth service
 * must support. It acts as a "contract" - any class that implements
 * this interface MUST provide implementations for all these methods.
 */
public interface AuthService {

    /**
     * Register a new user account.
     * 
     * @param request - contains fullName, email, password
     * @return AuthResponse with JWT token and user info
     * @throws RuntimeException if email already exists
     */
    AuthResponse register(RegisterRequest request);

    /**
     * Login with email and password.
     * 
     * @param request - contains email and password
     * @return AuthResponse with JWT token and user info
     * @throws RuntimeException if credentials are invalid
     */
    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(String token);

    /**
     * Validate a JWT token.
     * Used by other microservices to verify if a request is authenticated.
     * 
     * @param token - JWT token string
     * @return true if valid, false if invalid/expired
     */
    boolean validateToken(String token);

    /**
     * Get user details by their ID.
     * 
     * @param userId - the user's ID
     * @return UserResponse with user details
     */
    UserResponse getUserById(Long userId);

    /**
     * Get user details by their email.
     * 
     * @param email - the user's email
     * @return User entity
     */
    User getUserByEmail(String email);

    /**
     * Update user profile (name, mobile).
     * 
     * @param userId  - ID of the user to update
     * @param request - contains new fullName and mobile
     * @return updated UserResponse
     */
    UserResponse updateProfile(Long userId, UpdateProfileRequest request);

    /**
     * Change user's password.
     * 
     * @param userId  - ID of the user
     * @param request - contains currentPassword and newPassword
     */
    void changePassword(Long userId, ChangePasswordRequest request);

    List<SavedAddress> getSavedAddresses(Long userId);

    SavedAddress addSavedAddress(Long userId, SavedAddressRequest request);

    SavedAddress updateSavedAddress(Long userId, Long addressId, SavedAddressRequest request);

    void deleteSavedAddress(Long userId, Long addressId);

    /**
     * Get all users (Admin only).
     * 
     * @return list of all UserResponse objects
     */
    List<UserResponse> getAllUsers();
    Page<UserResponse> getAllUsers(Pageable pageable);

    /**
     * Suspend or activate a user account (Admin only).
     * 
     * @param userId - ID of the user to toggle
     * @param active - true to activate, false to suspend
     */
    void toggleUserStatus(Long userId, boolean active);

    /**
     * Delete a user account (Admin only).
     * 
     * @param userId - ID of the user to delete
     */
    void deleteUser(Long userId);
}

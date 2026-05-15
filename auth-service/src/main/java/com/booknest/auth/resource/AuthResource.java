package com.booknest.auth.resource;

import com.booknest.auth.dto.AuthDto.*;
import com.booknest.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * =====================================================
 * AuthResource - REST API Controller for Authentication
 * =====================================================
 * 
 * This class exposes HTTP endpoints that the frontend (React app)
 * can call to perform authentication operations.
 * 
 * REST API Design:
 * - POST /api/auth/register  → Create new account
 * - POST /api/auth/login     → Login
 * - GET  /api/auth/validate  → Check if token is valid
 * - GET  /api/auth/user/{id} → Get user profile
 * - PUT  /api/auth/user/{id} → Update profile
 * - PUT  /api/auth/password  → Change password
 * - GET  /api/auth/users     → Get all users (Admin)
 * - DELETE /api/auth/user/{id} → Delete user (Admin)
 * 
 * @RestController - combines @Controller + @ResponseBody
 *   This means every method returns data directly (as JSON),
 *   not a view template name
 * @RequestMapping - all endpoints start with /api/auth
 * @RequiredArgsConstructor - Lombok constructor injection
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthResource {

    // The service layer handles all business logic
    private final AuthService authService;

    /**
     * POST /api/auth/register
     * Register a new user account.
     * 
     * @Valid - triggers validation of the request body fields
     *   e.g., if email format is wrong, Spring returns a 400 error automatically
     * 
     * @RequestBody - converts the incoming JSON to a RegisterRequest object
     * 
     * @return 201 Created with JWT token and user info
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        // 201 Created status is appropriate when a new resource is created
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /api/auth/login
     * Login with email and password.
     * 
     * @return 200 OK with JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response); // 200 OK
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@RequestParam String token) {
        return ResponseEntity.ok(authService.refreshToken(token));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout() {
        return ResponseEntity.ok(new ApiResponse(true, "Logged out successfully"));
    }

    /**
     * GET /api/auth/validate?token=eyJhbGci...
     * Validate a JWT token.
     * Called by the API Gateway to verify requests before forwarding.
     * 
     * @RequestParam - reads the 'token' query parameter from the URL
     */
    @GetMapping("/validate")
    public ResponseEntity<ApiResponse> validateToken(@RequestParam String token) {
        boolean isValid = authService.validateToken(token);
        if (isValid) {
            return ResponseEntity.ok(new ApiResponse(true, "Token is valid"));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Token is invalid or expired"));
        }
    }

    /**
     * GET /api/auth/user/{userId}
     * Get a user's profile by their ID.
     * 
     * @PathVariable - reads the {userId} value from the URL path
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long userId,
                                                    @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                    @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        UserResponse user = authService.getUserById(userId);
        return ResponseEntity.ok(user);
    }

    /**
     * PUT /api/auth/user/{userId}
     * Update a user's profile (name, mobile).
     */
    @PutMapping("/user/{userId}")
    public ResponseEntity<UserResponse> updateProfile(
            @PathVariable Long userId,
            @RequestHeader(value = "X-User-Id", required = false) String requesterId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestBody UpdateProfileRequest request) {
        assertOwnerOrAdmin(userId, requesterId, role);
        UserResponse updated = authService.updateProfile(userId, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * PUT /api/auth/user/{userId}/password
     * Change user's password.
     */
    @PutMapping("/user/{userId}/password")
    public ResponseEntity<ApiResponse> changePassword(
            @PathVariable Long userId,
            @RequestHeader(value = "X-User-Id", required = false) String requesterId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody ChangePasswordRequest request) {
        assertOwnerOrAdmin(userId, requesterId, role);
        authService.changePassword(userId, request);
        return ResponseEntity.ok(new ApiResponse(true, "Password changed successfully"));
    }

    @GetMapping("/user/{userId}/addresses")
    public ResponseEntity<?> getSavedAddresses(@PathVariable Long userId,
                                               @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                               @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(authService.getSavedAddresses(userId));
    }

    @PostMapping("/user/{userId}/addresses")
    public ResponseEntity<?> addSavedAddress(@PathVariable Long userId,
                                             @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                             @RequestHeader(value = "X-User-Role", required = false) String role,
                                             @RequestBody SavedAddressRequest request) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.addSavedAddress(userId, request));
    }

    @PutMapping("/user/{userId}/addresses/{addressId}")
    public ResponseEntity<?> updateSavedAddress(@PathVariable Long userId,
                                                @PathVariable Long addressId,
                                                @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                @RequestHeader(value = "X-User-Role", required = false) String role,
                                                @RequestBody SavedAddressRequest request) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(authService.updateSavedAddress(userId, addressId, request));
    }

    @DeleteMapping("/user/{userId}/addresses/{addressId}")
    public ResponseEntity<ApiResponse> deleteSavedAddress(@PathVariable Long userId,
                                                          @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                          @RequestHeader(value = "X-User-Role", required = false) String role,
                                                          @PathVariable Long addressId) {
        assertOwnerOrAdmin(userId, requesterId, role);
        authService.deleteSavedAddress(userId, addressId);
        return ResponseEntity.ok(new ApiResponse(true, "Address deleted successfully"));
    }

    /**
     * GET /api/auth/users
     * Get all users - Admin only.
     */
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(@RequestHeader(value = "X-User-Role", required = false) String role) {
        assertAdmin(role);
        return ResponseEntity.ok(authService.getAllUsers());
    }

    @GetMapping("/users/page")
    public ResponseEntity<Page<UserResponse>> getAllUsersPage(@RequestHeader(value = "X-User-Role", required = false) String role,
                                                              Pageable pageable) {
        assertAdmin(role);
        return ResponseEntity.ok(authService.getAllUsers(pageable));
    }

    /**
     * PUT /api/auth/user/{userId}/status?active=false
     * Suspend or activate a user account - Admin only.
     */
    @PutMapping("/user/{userId}/status")
    public ResponseEntity<ApiResponse> toggleUserStatus(
            @PathVariable Long userId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestParam boolean active) {
        assertAdmin(role);
        authService.toggleUserStatus(userId, active);
        String msg = active ? "User account activated" : "User account suspended";
        return ResponseEntity.ok(new ApiResponse(true, msg));
    }

    /**
     * DELETE /api/auth/user/{userId}
     * Delete a user account - Admin only.
     */
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable Long userId,
                                                  @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertAdmin(role);
        authService.deleteUser(userId);
        return ResponseEntity.ok(new ApiResponse(true, "User deleted successfully"));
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
}

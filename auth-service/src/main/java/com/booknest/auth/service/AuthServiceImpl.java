package com.booknest.auth.service;

import com.booknest.auth.config.JwtUtil;
import com.booknest.auth.dto.AuthDto.*;
import com.booknest.auth.entity.SavedAddress;
import com.booknest.auth.entity.User;
import com.booknest.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

/**
 * =====================================================
 * AuthServiceImpl - Business Logic for Authentication
 * =====================================================
 * 
 * This class implements the AuthService interface.
 * It contains the actual business logic for user registration,
 * login, token validation, and user management.
 * 
 * @Service - marks this as a Spring service bean
 * @RequiredArgsConstructor - Lombok generates a constructor for final fields
 *   This is used for "Constructor Injection" (the recommended way to inject dependencies)
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    // Spring automatically injects these dependencies via constructor injection
    private final UserRepository userRepository;    // For DB operations
    private final PasswordEncoder passwordEncoder;  // For hashing passwords (BCrypt)
    private final JwtUtil jwtUtil;                  // For JWT token operations

    /**
     * Register a new user.
     * 
     * Steps:
     * 1. Check if email is already taken
     * 2. Hash the password (NEVER store plain text!)
     * 3. Create and save the User entity
     * 4. Generate a JWT token
     * 5. Return the token and user info
     */
    @Override
    public AuthResponse register(RegisterRequest request) {
        // Step 1: Check if email already exists in database
        if (userRepository.existsByEmail(request.getEmail())) {
            // Throw exception - Spring will handle this and return an error response
            throw new RuntimeException("Email already registered: " + request.getEmail());
        }

        // Step 2: Create a new User entity
        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());

        // Step 3: Hash the password before saving!
        // passwordEncoder.encode() uses BCrypt algorithm
        // BCrypt generates a different hash every time (salted), so "password123"
        // will never look the same in the database
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        
        user.setMobile(request.getMobile());
        user.setRole("CUSTOMER"); // All new registrations are customers
        user.setProvider("LOCAL"); // Registered via email/password

        // Step 4: Save user to database
        User savedUser = userRepository.save(user);

        // Step 5: Generate JWT token for the new user
        String token = jwtUtil.generateToken(
                savedUser.getEmail(),
                savedUser.getUserId(),
                savedUser.getRole()
        );

        // Step 6: Return the token with user details
        return new AuthResponse(token, savedUser.getUserId(), 
                savedUser.getFullName(), savedUser.getEmail(), savedUser.getRole());
    }

    /**
     * Login an existing user.
     * 
     * Steps:
     * 1. Find user by email
     * 2. Verify password using BCrypt
     * 3. Check if account is active
     * 4. Generate JWT token
     * 5. Return token and user info
     */
    @Override
    public AuthResponse login(LoginRequest request) {
        // Step 1: Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("No account found with email: " + request.getEmail()));

        if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
            throw new RuntimeException("This account uses " + user.getProvider() + " sign-in. Continue with that provider.");
        }

        // Step 2: Verify the password
        // passwordEncoder.matches() compares plain text with the stored hash
        // This is safe because BCrypt knows how to compare them
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid password. Please try again.");
        }

        // Step 3: Check if account is active (not suspended)
        if (!user.isActive()) {
            throw new RuntimeException("Your account has been suspended. Please contact support.");
        }

        // Step 4: Generate JWT token
        String token = jwtUtil.generateToken(user.getEmail(), user.getUserId(), user.getRole());

        // Step 5: Return token with user info
        return new AuthResponse(token, user.getUserId(), 
                user.getFullName(), user.getEmail(), user.getRole());
    }

    @Override
    public AuthResponse refreshToken(String token) {
        if (!jwtUtil.validateToken(token)) {
            throw new RuntimeException("Token is invalid or expired");
        }

        String email = jwtUtil.extractEmail(token);
        User user = getUserByEmail(email);
        String refreshedToken = jwtUtil.generateToken(user.getEmail(), user.getUserId(), user.getRole());
        return new AuthResponse(refreshedToken, user.getUserId(),
                user.getFullName(), user.getEmail(), user.getRole());
    }

    /**
     * Validate a JWT token.
     * Used by the API Gateway to check if requests are authenticated.
     */
    @Override
    public boolean validateToken(String token) {
        // Delegate to JwtUtil for actual validation logic
        return jwtUtil.validateToken(token);
    }

    /**
     * Get a user by their ID.
     * Converts the User entity to a UserResponse DTO (safe to send to client).
     */
    @Override
    public UserResponse getUserById(Long userId) {
        // Find user or throw exception if not found
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        // Convert entity to DTO
        return mapToUserResponse(user);
    }

    /**
     * Get a user entity by email.
     * Used internally by the application.
     */
    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    }

    /**
     * Update user profile information.
     */
    @Override
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        // Find existing user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        // Update only the fields that are provided (not null)
        if (request.getFullName() != null && !request.getFullName().isEmpty()) {
            user.setFullName(request.getFullName());
        }
        if (request.getMobile() != null) {
            user.setMobile(request.getMobile());
        }

        // Save the updated user
        User updatedUser = userRepository.save(user);
        return mapToUserResponse(updatedUser);
    }

    /**
     * Change user's password.
     * 
     * Security: Always verify the old password before allowing change.
     */
    @Override
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        // Verify current password is correct
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Current password is incorrect.");
        }

        // Hash and save the new password
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    public List<SavedAddress> getSavedAddresses(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId))
                .getAddresses();
    }

    @Override
    public SavedAddress addSavedAddress(Long userId, SavedAddressRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        SavedAddress address = new SavedAddress();
        applyAddress(address, request, user);
        user.getAddresses().add(address);
        userRepository.save(user);
        return address;
    }

    @Override
    public SavedAddress updateSavedAddress(Long userId, Long addressId, SavedAddressRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        SavedAddress address = user.getAddresses().stream()
                .filter(item -> item.getAddressId().equals(addressId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Address not found: " + addressId));

        applyAddress(address, request, user);
        userRepository.save(user);
        return address;
    }

    @Override
    public void deleteSavedAddress(Long userId, Long addressId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        boolean removed = user.getAddresses().removeIf(address -> address.getAddressId().equals(addressId));
        if (!removed) {
            throw new RuntimeException("Address not found: " + addressId);
        }
        if (user.getAddresses().stream().noneMatch(SavedAddress::isDefaultAddress) && !user.getAddresses().isEmpty()) {
            user.getAddresses().get(0).setDefaultAddress(true);
        }
        userRepository.save(user);
    }

    /**
     * Get all users - Admin only.
     * Uses Java Streams to convert each User entity to UserResponse DTO.
     */
    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()  // Get all users from DB
                .stream()                // Convert to Stream for processing
                .map(this::mapToUserResponse) // Convert each User to UserResponse
                .collect(Collectors.toList()); // Collect back to List
    }

    @Override
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::mapToUserResponse);
    }

    /**
     * Toggle user active/suspended status - Admin only.
     */
    @Override
    public void toggleUserStatus(Long userId, boolean active) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        user.setActive(active);
        userRepository.save(user);
    }

    /**
     * Delete a user account - Admin only.
     */
    @Override
    public void deleteUser(Long userId) {
        // Check user exists before deleting
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found with ID: " + userId);
        }
        userRepository.deleteById(userId);
    }

    /**
     * Helper method: Convert User entity to UserResponse DTO.
     * 
     * This is a "mapper" method - it copies fields from User entity
     * to UserResponse DTO. We use this to avoid exposing sensitive
     * fields like passwordHash to the client.
     */
    private UserResponse mapToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setUserId(user.getUserId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setProvider(user.getProvider());
        response.setMobile(user.getMobile());
        response.setActive(user.isActive());
        response.setCreatedAt(user.getCreatedAt() != null ? user.getCreatedAt().toString() : null);
        response.setAddresses(user.getAddresses());
        return response;
    }

    private void applyAddress(SavedAddress address, SavedAddressRequest request, User user) {
        if (request.getRecipientName() == null || request.getRecipientName().isBlank()) {
            throw new RuntimeException("Recipient name is required");
        }
        if (request.getMobileNumber() == null || request.getMobileNumber().isBlank()) {
            throw new RuntimeException("Mobile number is required");
        }
        if (request.getStreetAddress() == null || request.getStreetAddress().isBlank()) {
            throw new RuntimeException("Street address is required");
        }
        if (request.getCity() == null || request.getCity().isBlank()
                || request.getState() == null || request.getState().isBlank()
                || request.getPincode() == null || request.getPincode().isBlank()) {
            throw new RuntimeException("City, state, and pincode are required");
        }

        address.setUser(user);
        address.setLabel(request.getLabel() == null || request.getLabel().isBlank() ? "Saved Address" : request.getLabel());
        address.setRecipientName(request.getRecipientName());
        address.setMobileNumber(request.getMobileNumber());
        address.setFlatNumber(request.getFlatNumber());
        address.setStreetAddress(request.getStreetAddress());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPincode(request.getPincode());
        address.setCountry(request.getCountry() == null || request.getCountry().isBlank() ? "India" : request.getCountry());

        if (request.isDefaultAddress() || user.getAddresses().isEmpty()) {
            user.getAddresses().forEach(item -> item.setDefaultAddress(false));
            address.setDefaultAddress(true);
        }
    }
}

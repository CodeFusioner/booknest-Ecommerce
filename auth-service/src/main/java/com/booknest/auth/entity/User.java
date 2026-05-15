package com.booknest.auth.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================
 * User Entity - Represents a user in the BookNest system
 * =====================================================
 * 
 * This class maps to the 'users' table in the database.
 * 
 * @Entity    - tells JPA this is a database table
 * @Table     - specifies the table name
 * @Data      - Lombok generates getters, setters, toString, equals, hashCode
 * @NoArgsConstructor - Lombok generates a no-argument constructor
 * @AllArgsConstructor - Lombok generates a constructor with all fields
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    /**
     * Primary key - auto-incremented by the database
     * @Id marks this as the primary key
     * @GeneratedValue(IDENTITY) means MySQL will auto-increment this
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    /**
     * Full name of the user
     * @Column(nullable = false) means this field cannot be empty in DB
     */
    @NotBlank(message = "Full name is required")
    @Column(nullable = false)
    private String fullName;

    /**
     * Email address - must be unique (no two users can have same email)
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Please enter a valid email")
    @Column(nullable = false, unique = true)
    private String email;

    /**
     * Hashed password - we NEVER store plain text passwords!
     * BCrypt is used to hash passwords before saving
     * nullable = true because OAuth users don't have passwords
     */
    @Column(nullable = true)
    private String passwordHash;

    /**
     * Role: "CUSTOMER" or "ADMIN"
     * Used for role-based access control (RBAC)
     */
    @Column(nullable = false)
    private String role = "CUSTOMER"; // Default role is CUSTOMER

    /**
     * Login provider: "LOCAL" (email/password) or "GITHUB" (OAuth)
     */
    @Column(nullable = false)
    private String provider = "LOCAL";

    /**
     * Mobile number (optional)
     */
    private Long mobile;

    /**
     * Account creation timestamp - automatically set when user registers
     * updatable = false means this value cannot be changed after creation
     */
    @Column(updatable = false)
    private LocalDateTime createdAt;

    /**
     * Whether the account is active (not suspended by admin)
     */
    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<SavedAddress> addresses = new ArrayList<>();

    /**
     * This method runs BEFORE the entity is first saved to the database.
     * It sets the createdAt timestamp automatically.
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

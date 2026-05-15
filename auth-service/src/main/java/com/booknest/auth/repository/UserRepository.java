package com.booknest.auth.repository;

import com.booknest.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * =====================================================
 * UserRepository - Database Access Layer for Users
 * =====================================================
 * 
 * This interface extends JpaRepository which gives us FREE database
 * operations like save(), findById(), findAll(), delete() etc.
 * 
 * We just declare the method signatures and Spring Data JPA
 * automatically generates the SQL queries based on the method names!
 * 
 * Example: findByEmail(String email) → SELECT * FROM users WHERE email = ?
 * 
 * @Repository marks this as a Spring-managed repository bean
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find a user by their email address.
     * Returns Optional<User> to safely handle the case where no user is found
     * (instead of returning null which can cause NullPointerException).
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if a user with the given email already exists.
     * Used during registration to prevent duplicate accounts.
     */
    boolean existsByEmail(String email);

    /**
     * Find all users with a specific role (e.g., "CUSTOMER" or "ADMIN").
     * Used by admin to list all customers.
     */
    List<User> findByRole(String role);

    /**
     * Find all users by their active status.
     * Used by admin to see suspended users.
     */
    List<User> findByActive(boolean active);
}

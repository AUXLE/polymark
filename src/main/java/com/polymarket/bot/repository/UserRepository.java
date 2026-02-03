package com.polymarket.bot.repository;

import com.polymarket.bot.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for User entity operations.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find user by email address
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Find user by wallet address
     */
    Optional<User> findByWalletAddress(String walletAddress);
    
    /**
     * Find user by auth user ID
     */
    Optional<User> findByAuthUserId(UUID authUserId);
    
    /**
     * Find all active users
     */
    List<User> findByActiveTrue();
    
    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);
    
    /**
     * Check if wallet address exists
     */
    boolean existsByWalletAddress(String walletAddress);
    
    /**
     * Find users by role
     */
    List<User> findByRole(String role);
    
    /**
     * Count active users
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.active = true")
    long countActiveUsers();
}

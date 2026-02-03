package com.polymarket.bot.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * User entity representing a trading bot user.
 * Maps to the 'users' table in Supabase.
 */
@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_user_email", columnList = "email", unique = true),
    @Index(name = "idx_user_wallet", columnList = "wallet_address", unique = true)
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "auth_user_id")
    private UUID authUserId;

    @NotBlank
    @Email
    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "wallet_address", unique = true, length = 42)
    private String walletAddress;

    @Column(name = "encrypted_private_key", columnDefinition = "TEXT")
    private String encryptedPrivateKey;

    @NotNull
    @Positive
    @Column(name = "max_position_size", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal maxPositionSize = BigDecimal.valueOf(100.00);

    @NotNull
    @Positive
    @Column(name = "max_positions", nullable = false)
    @Builder.Default
    private Integer maxPositions = 5;

    @NotNull
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @NotBlank
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String role = "USER";

    @NotNull
    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @NotNull
    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}

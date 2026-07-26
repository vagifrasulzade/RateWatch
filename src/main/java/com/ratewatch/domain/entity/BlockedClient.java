package com.ratewatch.domain.entity;

import com.ratewatch.domain.enums.BlockReason;
import com.ratewatch.domain.enums.ClientType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "blocked_client")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class BlockedClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_key", nullable = false, length = 160)
    private String clientKey;

    @Enumerated(EnumType.STRING)
    @Column(name = "client_type", nullable = false, length = 20)
    private ClientType clientType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private BlockReason reason;

    @Column(name = "policy_name", length = 80)
    private String policyName;

    @Column(name = "blocked_at", nullable = false)
    private Instant blockedAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private Boolean active;

    @Column(name = "unblocked_by", length = 120)
    private String unblockedBy;

    @Column(name = "unblocked_at")
    private Instant unblockedAt;

    @PrePersist
    void onCreate() {
        if (blockedAt == null) blockedAt = Instant.now();
        if (active == null) active = true;
    }
}


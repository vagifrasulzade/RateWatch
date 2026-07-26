package com.ratewatch.repository;

import com.ratewatch.domain.entity.BlockedClient;
import com.ratewatch.domain.enums.ClientType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface BlockedClientRepository extends JpaRepository<BlockedClient, Long> {

    Optional<BlockedClient> findByClientKeyAndClientTypeAndActiveTrue(String clientKey, ClientType clientType);

    Page<BlockedClient> findByActiveTrue(Pageable pageable);

    Page<BlockedClient> findByClientKeyContainingIgnoreCaseAndActiveTrue(String q, Pageable pageable);

    @Modifying
    @Query("""
        UPDATE BlockedClient b
           SET b.active = false, b.unblockedAt = :now, b.unblockedBy = 'SYSTEM'
         WHERE b.active = true AND b.expiresAt < :now
        """)
    int deactivateExpired(@Param("now") Instant now);
}

package com.ratewatch.repository;

import com.ratewatch.domain.entity.RateLimitPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RateLimitPolicyRepository extends JpaRepository<RateLimitPolicy, Long> {
    List<RateLimitPolicy> findByEnabledTrueOrderByPriorityAsc();
    boolean existsByName(String name);
}

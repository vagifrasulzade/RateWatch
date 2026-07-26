package com.ratewatch.service;

import com.ratewatch.domain.entity.RateLimitPolicy;
import com.ratewatch.dto.request.CreatePolicyRequest;
import com.ratewatch.dto.request.UpdatePolicyRequest;
import com.ratewatch.exception.PolicyNotFoundException;
import com.ratewatch.mapper.PolicyMapper;
import com.ratewatch.repository.RateLimitPolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PolicyService {

    private final RateLimitPolicyRepository repository;
    private final PolicyMapper mapper;

    @Transactional(readOnly = true)
    public List<RateLimitPolicy> list() { return repository.findAll(); }

    @Transactional(readOnly = true)
    public RateLimitPolicy get(Long id) {
        return repository.findById(id).orElseThrow(() -> new PolicyNotFoundException(id));
    }

    @Transactional
    @CacheEvict(value = "policies", allEntries = true)
    public RateLimitPolicy create(CreatePolicyRequest req) {
        RateLimitPolicy p = mapper.toEntity(req);
        if (p.getEnabled() == null) p.setEnabled(true);
        if (p.getPriority() == null) p.setPriority(100);
        return repository.save(p);
    }

    @Transactional
    @CacheEvict(value = "policies", allEntries = true)
    public RateLimitPolicy update(Long id, UpdatePolicyRequest req) {
        RateLimitPolicy p = get(id);
        mapper.updateEntity(p, req);
        return p;
    }

    @Transactional
    @CacheEvict(value = "policies", allEntries = true)
    public void delete(Long id) {
        if (!repository.existsById(id)) throw new PolicyNotFoundException(id);
        repository.deleteById(id);
    }
}

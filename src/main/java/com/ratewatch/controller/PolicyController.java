package com.ratewatch.controller;

import com.ratewatch.dto.request.CreatePolicyRequest;
import com.ratewatch.dto.request.UpdatePolicyRequest;
import com.ratewatch.dto.response.PolicyResponse;
import com.ratewatch.mapper.PolicyMapper;
import com.ratewatch.service.PolicyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/admin/policies")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Policies")
public class PolicyController {

    private final PolicyService service;
    private final PolicyMapper mapper;

    @GetMapping
    public List<PolicyResponse> list() {

        return service.list().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public PolicyResponse get(@PathVariable Long id) {

        return mapper.toResponse(service.get(id));
    }

    @PostMapping
    public ResponseEntity<PolicyResponse> create(@Valid @RequestBody CreatePolicyRequest req) {
        var created = service.create(req);
        return ResponseEntity
            .created(URI.create("/api/admin/policies/" + created.getId()))
            .body(mapper.toResponse(created));
    }

    @PatchMapping("/{id}")
    public PolicyResponse update(@PathVariable Long id, @RequestBody UpdatePolicyRequest req) {
        return mapper.toResponse(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

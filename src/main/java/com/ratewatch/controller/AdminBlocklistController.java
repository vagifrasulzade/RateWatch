package com.ratewatch.controller;

import com.ratewatch.domain.entity.BlockedClient;
import com.ratewatch.domain.enums.BlockReason;
import com.ratewatch.domain.enums.ClientType;
import com.ratewatch.dto.request.UnblockRequest;
import com.ratewatch.dto.response.BlockedClientResponse;
import com.ratewatch.exception.ClientNotBlockedException;
import com.ratewatch.mapper.BlockedClientMapper;
import com.ratewatch.repository.BlockedClientRepository;
import com.ratewatch.service.BlocklistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/admin/blocklist")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Blocklist")
public class AdminBlocklistController {

    private final BlockedClientRepository repository;
    private final BlocklistService blocklistService;
    private final BlockedClientMapper mapper;

    @GetMapping
    public Page<BlockedClientResponse> list(@RequestParam(required = false) String q, @ParameterObject Pageable pageable) {
        Page<BlockedClient> page = (q == null || q.isBlank())
            ? repository.findByActiveTrue(pageable)
            : repository.findByClientKeyContainingIgnoreCaseAndActiveTrue(q, pageable);
        return page.map(mapper::toResponse);
    }

    @PostMapping("/unblock")
    public void unblock(@Valid @RequestBody UnblockRequest req,
                        @AuthenticationPrincipal String adminName) {
        boolean ok = blocklistService.unblock(req.clientKey(), req.clientType(),
                                              adminName == null ? "ADMIN" : adminName);
        if (!ok) throw new ClientNotBlockedException(req.clientKey());
    }

    @PostMapping("/block")
    public BlockedClientResponse blockManual(
            @RequestParam String clientKey,
            @RequestParam ClientType clientType,
            @RequestParam long seconds) {
        var bc = blocklistService.block(clientKey, clientType,
                BlockReason.MANUAL, "manual", Duration.ofSeconds(seconds));
        return mapper.toResponse(bc);
    }
}

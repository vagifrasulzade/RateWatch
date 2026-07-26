package com.ratewatch.filter;

import com.ratewatch.domain.entity.RateLimitPolicy;
import com.ratewatch.domain.enums.ClientType;
import com.ratewatch.domain.enums.PolicyScope;
import com.ratewatch.dto.response.RateLimitDecision;
import com.ratewatch.security.ClientIdentifierResolver;
import com.ratewatch.security.ClientIdentifierResolver.ClientId;
import com.ratewatch.service.AuditService;
import com.ratewatch.service.BlocklistService;
import com.ratewatch.service.PolicyResolverService;
import com.ratewatch.service.RateLimitService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final PolicyResolverService policyResolver;
    private final RateLimitService rateLimitService;
    private final BlocklistService blocklistService;
    private final ClientIdentifierResolver clientResolver;
    private final AuditService auditService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest req) {
        String path = req.getRequestURI();
        return path.startsWith("/actuator")
            || path.startsWith("/v3/api-docs")
            || path.startsWith("/swagger-ui");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        RateLimitPolicy policy = policyResolver.resolve(req.getRequestURI(), req.getMethod())
                                               .orElseGet(policyResolver::fallback);
        ClientId client = resolveClient(req, policy);

        if (blocklistService.isBlocked(client.key())) {
            long retry = blocklistService.timeUntilUnblock(client.key()).toSeconds();
            writeBlocked(res, retry, policy.getName());
            auditService.record("BLOCKED_REQUEST", client.key(), client.type(),
                    req.getRequestURI(), req.getMethod(), policy.getName(),
                    Map.of("retryAfter", retry));
            return;
        }

        RateLimitDecision decision = rateLimitService.check(client.key(), policy);
        setStandardHeaders(res, decision);

        if (!decision.isAllowed()) {
            boolean blocked = blocklistService.registerViolation(client.key(), client.type(), policy);
            long retry = blocked
                    ? policy.getBlockDurationMs() / 1000
                    : Math.max(1, decision.getRetryAfter().toSeconds());
            writeThrottled(res, retry, policy.getName(), blocked);
            auditService.record(blocked ? "AUTO_BLOCKED" : "RATE_LIMITED",
                    client.key(), client.type(), req.getRequestURI(), req.getMethod(),
                    policy.getName(), Map.of("retryAfter", retry, "remaining", decision.getRemaining()));
            return;
        }

        chain.doFilter(req, res);
    }

    private ClientId resolveClient(HttpServletRequest req, RateLimitPolicy policy) {
        ClientId c = clientResolver.resolve(req);
        if (policy.getScope() == PolicyScope.IP) {
            return new ClientId("i:" + clientResolver.extractIp(req), ClientType.IP);
        }
        return c;
    }

    private void setStandardHeaders(HttpServletResponse res, RateLimitDecision d) {
        res.setHeader("X-RateLimit-Limit", String.valueOf(d.getLimit()));
        res.setHeader("X-RateLimit-Remaining", String.valueOf(d.getRemaining()));
        res.setHeader("X-RateLimit-Policy", d.getPolicyName());
    }

    private void writeThrottled(HttpServletResponse res, long retry, String policy, boolean blocked)
            throws IOException {
        res.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        res.setHeader("Retry-After", String.valueOf(retry));
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.getWriter().write(
            "{\"error\":\"TOO_MANY_REQUESTS\",\"policy\":\"" + policy +
            "\",\"retryAfterSeconds\":" + retry +
            ",\"blocked\":" + blocked + "}");
    }

    private void writeBlocked(HttpServletResponse res, long retry, String policy) throws IOException {
        res.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        res.setHeader("Retry-After", String.valueOf(retry));
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.getWriter().write(
            "{\"error\":\"CLIENT_BLOCKED\",\"policy\":\"" + policy +
            "\",\"retryAfterSeconds\":" + retry + "}");
    }
}

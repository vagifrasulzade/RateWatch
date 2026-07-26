package com.ratewatch.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.List;

@Configuration
public class RedisConfig {

    private static final String TOKEN_BUCKET_LUA = """
        local key = KEYS[1]
        local capacity = tonumber(ARGV[1])
        local refill_tokens = tonumber(ARGV[2])
        local refill_ms = tonumber(ARGV[3])
        local now_ms = tonumber(ARGV[4])
        local requested = tonumber(ARGV[5])

        local data = redis.call('HMGET', key, 'tokens', 'ts')
        local tokens = tonumber(data[1])
        local ts = tonumber(data[2])

        if tokens == nil then
          tokens = capacity
          ts = now_ms
        end

        local elapsed = math.max(0, now_ms - ts)
        local refill = (elapsed / refill_ms) * refill_tokens
        tokens = math.min(capacity, tokens + refill)

        local allowed = 0
        if tokens >= requested then
          tokens = tokens - requested
          allowed = 1
        end

        redis.call('HMSET', key, 'tokens', tokens, 'ts', now_ms)
        redis.call('PEXPIRE', key, refill_ms * 2)

        local retry_ms = 0
        if allowed == 0 then
          retry_ms = math.ceil(((requested - tokens) / refill_tokens) * refill_ms)
        end
        return { allowed, math.floor(tokens), retry_ms }
        """;

    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory cf) {
        return new StringRedisTemplate(cf);
    }

    @Bean
    @SuppressWarnings("rawtypes")
    public DefaultRedisScript<List> tokenBucketScript() {
        DefaultRedisScript<List> script = new DefaultRedisScript<>();
        script.setScriptText(TOKEN_BUCKET_LUA);
        script.setResultType(List.class);
        return script;
    }
}

package org.juno.gateway.ratelimit.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class RateLimiterService {

    private final StringRedisTemplate redisTemplate;
    private DefaultRedisScript<List> script;

    @Value("${rate-limit.requests-per-minute:100}")
    private int maxRequests;

    @Value("${rate-limit.window-seconds:60}")
    private int windowSeconds;

    public RateLimiterService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @PostConstruct
    public void init() {
        script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("rate_limiter.lua"));
        script.setResultType(List.class);
    }

    public RateLimitResult isAllowed(String identifier) {
        String key = "rate_limit:" + identifier;
        long now = System.currentTimeMillis();
        long windowMs = windowSeconds * 1000L;

        @SuppressWarnings("unchecked")
        List<Long> result = redisTemplate.execute(
                script,
                Collections.singletonList(key),
                String.valueOf(now),
                String.valueOf(windowMs),
                String.valueOf(maxRequests)
        );

        if (result == null || result.isEmpty()) {
            return new RateLimitResult(true, maxRequests - 1, windowSeconds);
        }

        boolean allowed = result.get(0) == 1L;
        long remaining = result.get(1);

        return new RateLimitResult(allowed, remaining, windowSeconds);
    }

    public record RateLimitResult(boolean isAllowed, long remaining, long windowSeconds) {}
}

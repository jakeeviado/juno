package org.juno.gateway.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class UserServiceClient {

    private static final Logger log = LoggerFactory.getLogger(UserServiceClient.class);
    private final RestClient restClient;

    public UserServiceClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder
                .baseUrl("http://user-service:8081") // Base URL of downstream service
                .build();
    }

    /**
     * Executes request with Circuit Breaker and Retry protection.
     * Name MUST match the instance keys in application.yml.
     */
    @CircuitBreaker(name = "userService", fallbackMethod = "userServiceFallback")
    @Retry(name = "userService")
    public String getUserProfile(String userId) {
        log.info("Fetching profile from user-service for ID: {}", userId);
        return restClient.get()
                .uri("/users/{id}", userId)
                .retrieve()
                .body(String.class);
    }

    /**
     * Fallback method executed when:
     * 1. The Circuit is OPEN (service is down).
     * 2. All Retries fail.
     * Note: Signature must match original method + Throwable parameter.
     */
    public String userServiceFallback(String userId, Throwable exception) {
        log.error("UserService failed for userId {}. Cause: {}", userId, exception.getMessage());
        return """
            {
                "status": "DEGRADED",
                "message": "User service is temporarily unavailable. Returning cached or fallback response.",
                "userId": "%s"
            }
            """.formatted(userId);
    }
}

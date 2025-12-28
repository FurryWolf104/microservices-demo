package org.example.controller;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/circuit-breaker")
    @CircuitBreaker(name = "userService", fallbackMethod = "circuitBreakerTestFallback")
    public ResponseEntity<String> testCircuitBreaker() {
        // Имитируем сбой для тестирования Circuit Breaker
        if (Math.random() > 0.5) {
            throw new RuntimeException("Simulated error for Circuit Breaker test");
        }

        return ResponseEntity.ok("Circuit Breaker test - OK");
    }

    private ResponseEntity<String> circuitBreakerTestFallback(Throwable t) {
        return ResponseEntity.ok("Circuit Breaker test - FALLBACK (Original error: " + t.getMessage() + ")");
    }

    @GetMapping("/retry")
    @CircuitBreaker(name = "userService", fallbackMethod = "retryTestFallback")
    public ResponseEntity<String> testRetry() {
        // Имитируем временную ошибку для тестирования Retry
        double random = Math.random();
        if (random > 0.3) {
            throw new RuntimeException("Simulated error for Retry test (random: " + random + ")");
        }

        return ResponseEntity.ok("Retry test - OK after attempts");
    }

    private ResponseEntity<String> retryTestFallback(Throwable t) {
        return ResponseEntity.ok("Retry test - FALLBACK after all retries (Error: " + t.getMessage() + ")");
    }
}
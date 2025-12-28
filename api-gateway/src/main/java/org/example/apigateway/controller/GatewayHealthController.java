package org.example.apigateway.controller;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/gateway")
public class GatewayHealthController {

    @Autowired(required = false)
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @GetMapping("/circuit-breakers")
    public Mono<Map<String, Object>> getCircuitBreakers() {
        Map<String, Object> response = new HashMap<>();

        if (circuitBreakerRegistry != null) {
            Map<String, String> breakers = new HashMap<>();
            circuitBreakerRegistry.getAllCircuitBreakers().forEach(cb -> {
                breakers.put(cb.getName(), cb.getState().name());
            });
            response.put("circuitBreakers", breakers);
        } else {
            response.put("message", "CircuitBreakerRegistry not available");
        }

        return Mono.just(response);
    }

    @GetMapping("/status")
    public Mono<Map<String, String>> getStatus() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        status.put("gateway", "Spring Cloud Gateway");
        status.put("port", "8090");
        return Mono.just(status);
    }
}
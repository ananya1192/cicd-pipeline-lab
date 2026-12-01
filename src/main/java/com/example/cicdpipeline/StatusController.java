package com.example.cicdpipeline;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class StatusController {

    @GetMapping("/api/v1/status")
    public Map<String, String> getStatus() {
        return Map.of(
                "status", "UP",
                "application", "CI/CD Pipeline Lab"
        );
    }

    @GetMapping("/healthz")
    public Map<String, String> healthCheck() {
        return Map.of("health", "OK");
    }
}

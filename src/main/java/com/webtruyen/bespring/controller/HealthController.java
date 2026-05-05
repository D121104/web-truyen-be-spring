package com.webtruyen.bespring.controller;

import com.webtruyen.bespring.common.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/")
    public ApiResponse<Map<String, String>> root() {
        return ApiResponse.<Map<String, String>>builder()
                .message("Hello World!")
                .data(Map.of("message", "Hello World!"))
                .build();
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}

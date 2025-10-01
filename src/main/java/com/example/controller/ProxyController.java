package com.example.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.cache.CacheManager;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class ProxyController {

    private final WebClient webClient;
    private final String origin;

    public ProxyController(@Value("${origin.url}") String origin) {
        this.origin = origin;
        this.webClient = WebClient.builder().baseUrl(origin).build();
    }

    @RequestMapping("/**")
    public ResponseEntity<String> proxy(HttpServletRequest request) {
        String method = request.getMethod();
        String path = request.getRequestURI() + (request.getQueryString() != null ? "?" + request.getQueryString() : "");
        String cacheKey = method + ":" + path;

        // Only cache GET requests
        if (!"GET".equalsIgnoreCase(method)) {
            ResponseEntity<String> response = forward(path, method);
            return ResponseEntity.status(response.getStatusCode())
                    .headers(response.getHeaders())
                    .header("X-Cache", "BYPASS")
                    .body(response.getBody());
        }

        // Check cache
        String cachedBody = CacheManager.get(cacheKey);
        if (cachedBody != null) {
            return ResponseEntity.ok()
                    .header("X-Cache", "HIT")
                    .body(cachedBody);
        }

        // Fetch from origin
        ResponseEntity<String> response = forward(path, method);
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            CacheManager.put(cacheKey, response.getBody());
        }

        return ResponseEntity.status(response.getStatusCode())
                .headers(response.getHeaders())
                .header("X-Cache", "MISS")
                .body(response.getBody());
    }

    private ResponseEntity<String> forward(String path, String method) {
        return webClient.method(HttpMethod.valueOf(method))
                .uri(path)
                .retrieve()
                .toEntity(String.class)
                .block();
    }
}
package com.mazen.uberclone.apigateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.*;

@RestController
@RequestMapping("/swagger")
public class SwaggerAggregatorController {

    private final WebClient webClient = WebClient.create();

    private final Map<String, String> services = Map.of(
            "user-service", "http://localhost:8081/v3/api-docs" ,
            "ride-service", "http://localhost:8082/v3/api-docs",
            "notification-service", "http://localhost:8083/v3/api-docs",
            "location-service", "http://localhost:8084/v3/api-docs"
    );

    @GetMapping("/aggregate")
    public Mono<Map<String, Object>> aggregateSwagger() {
        List<Mono<Map>> calls = services.entrySet().stream()
                .map(entry -> webClient.get()
                        .uri(entry.getValue())
                        .retrieve()
                        .bodyToMono(Map.class)
                        .onErrorResume(e -> {
                            System.err.println("Failed to get Swagger from " + entry.getKey() + ": " + e.getMessage());
                            return Mono.just(Map.of()); // skip missing services
                        }))
                        .toList();
        return Mono.zip(calls, results -> mergeSwaggerDocs(Arrays.asList(results)));
    }
    private Map<String, Object> mergeSwaggerDocs(List<Object> swaggerDocs) {
        Map<String, Object> merged = new LinkedHashMap<>();
        merged.put("openapi", "3.0.1");

        Map<String, Object> info = new LinkedHashMap<>();
        info.put("title", "Uber Clone API Gateway");
        info.put("version", "v1");
        merged.put("info", info);

        Map<String, Object> paths = new LinkedHashMap<>();
        Map<String, Object> components = new LinkedHashMap<>();
        List<Map<String, Object>> tags = new ArrayList<>();

        for (Object docObj : swaggerDocs) {
            if (!(docObj instanceof Map)) continue;
            Map<String, Object> doc = (Map<String, Object>) docObj;

            // Merge paths
            Map<String, Object> docPaths = (Map<String, Object>) doc.get("paths");
            if (docPaths != null) {
                paths.putAll(docPaths);
            }

            // Merge components (schemas, responses, etc.)
            Map<String, Object> docComponents = (Map<String, Object>) doc.get("components");
            if (docComponents != null) {
                for (Map.Entry<String, Object> comp : docComponents.entrySet()) {
                    components.merge(comp.getKey(), comp.getValue(), (oldVal, newVal) -> {
                        if (oldVal instanceof Map && newVal instanceof Map) {
                            ((Map<String, Object>) oldVal).putAll((Map<String, Object>) newVal);
                            return oldVal;
                        }
                        return oldVal;
                    });
                }
            }

            // Merge tags
            List<Map<String, Object>> docTags = (List<Map<String, Object>>) doc.get("tags");
            if (docTags != null) {
                tags.addAll(docTags);
            }
        }

        merged.put("paths", paths);
        merged.put("components", components);
        merged.put("tags", tags);

        return merged;
    }
}

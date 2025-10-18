package com.mazen.uberclone.user_service.controller;

import com.mazen.uberclone.user_service.entity.User;
import com.mazen.uberclone.user_service.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor

@Tag(name = "User", description = "User operations")
public class UserController {

    private final UserRepository userRepository;

    @Operation(summary = "Get user by ID")
    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable("userId") String userId) {
        return userRepository.findById(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Get user by phone number")
    @GetMapping("/phone/{phoneNumber}")
    public ResponseEntity<User> getUserByPhone(@PathVariable("phoneNumber") String phoneNumber) {
        return userRepository.findByPhoneNumber(phoneNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    private AtomicInteger counter = new AtomicInteger(0);
    private volatile boolean shouldFail = false;

    // Endpoint that simulates slow response
    @GetMapping("/test-slow")
    public String testSlow() throws InterruptedException {
        Thread.sleep(6000); // Sleep for 6 seconds (exceeds your 5s timeout)
        return "This response is too slow!";
    }

    // Endpoint that fails on demand
    @GetMapping("/test-fail")
    public String testFail() {
        if (shouldFail) {
            throw new RuntimeException("Service intentionally failed!");
        }
        return "Service is working fine";
    }

    // Endpoint that fails 50% of the time
    @GetMapping("/test-intermittent")
    public String testIntermittent() {
        int count = counter.incrementAndGet();
        if (count % 2 == 0) {
            throw new RuntimeException("Intermittent failure!");
        }
        return "Request successful: " + count;
    }

    // Control endpoint to enable/disable failures
    @PostMapping("/test-control")
    public String controlFailures(@RequestParam(name="fail") boolean fail) {
        shouldFail = fail;
        return "Failure mode set to: " + fail;
    }

    // Reset counter
    @PostMapping("/test-reset")
    public String reset() {
        counter.set(0);
        shouldFail = false;
        return "Test state reset";
    }
}
package com.mazen.uberclone.user_service.controller;

import com.mazen.uberclone.user_service.entity.User;
import com.mazen.uberclone.user_service.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin operations")
public class AdminController {

    private final UserRepository userRepository;

    @Operation(summary = "Get users by pagination")
    @GetMapping("/users")
    public ResponseEntity<Page<User>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(userRepository.findAll(PageRequest.of(page, size)));
    }

    @Operation(summary = "Get drivers only")
    @GetMapping("/users/drivers")
    public ResponseEntity<List<User>> getAllDrivers() {
        return ResponseEntity.ok(
                userRepository.findAll().stream()
                        .filter(u -> u.getRole() == User.UserRole.DRIVER)
                        .toList()
        );
    }

    @Operation(summary = "Get riders only")
    @GetMapping("/users/riders")
    public ResponseEntity<List<User>> getAllRiders() {
        return ResponseEntity.ok(
                userRepository.findAll().stream()
                        .filter(u -> u.getRole() == User.UserRole.RIDER)
                        .toList()
        );
    }

    @Operation(summary = "change user status by user ID")
    @PatchMapping("/users/{userId}/status")
    public ResponseEntity<User> updateUserStatus(
            @PathVariable String userId,
            @RequestParam Boolean isActive) {
        return userRepository.findById(userId)
                .map(user -> {
                    user.setIsActive(isActive);
                    return ResponseEntity.ok(userRepository.save(user));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Get user details by user ID")
    @GetMapping("/users/{userId}")
    public ResponseEntity<User> getUserDetails(@PathVariable String userId) {
        return userRepository.findById(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
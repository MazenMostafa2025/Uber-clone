package com.mazen.uberclone.user_service.controller;

import com.mazen.uberclone.user_service.dto.AuthRequest;
import com.mazen.uberclone.user_service.dto.AuthResponse;
import com.mazen.uberclone.user_service.dto.VerifyOtpRequest;
import com.mazen.uberclone.user_service.entity.OtpVerification;
import com.mazen.uberclone.user_service.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Authentication operations")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "send otp by phone number")
    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(@RequestBody AuthRequest request) {
        authService.sendOtp(request);
        return ResponseEntity.ok("OTP sent successfully");
    }

    @Operation(summary = "verify otp")
    @PostMapping("/verify-otp")
    public ResponseEntity<AuthResponse> verifyOtp(@RequestBody VerifyOtpRequest request) {
        return ResponseEntity.ok(authService.verifyOtp(request));
    }
}
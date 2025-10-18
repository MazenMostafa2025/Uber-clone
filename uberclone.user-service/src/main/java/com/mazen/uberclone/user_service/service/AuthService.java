package com.mazen.uberclone.user_service.service;

import com.mazen.uberclone.event.NotificationEvent;
import com.mazen.uberclone.user_service.dto.AuthRequest;
import com.mazen.uberclone.user_service.dto.AuthResponse;
import com.mazen.uberclone.user_service.dto.VerifyOtpRequest;
import com.mazen.uberclone.user_service.entity.OtpVerification;
import com.mazen.uberclone.user_service.entity.User;
import com.mazen.uberclone.user_service.repository.OtpVerificationRepository;
import com.mazen.uberclone.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
//import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final OtpVerificationRepository otpRepository;
    private final TwilioService twilioService;
    private final JwtService jwtService;
//    private final KafkaTemplate kafkaTemplate;
    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public void sendOtp(AuthRequest request) {
        String phoneNumber = request.getPhoneNumber();

        // Clean up expired OTPs
        otpRepository.deleteByPhoneNumberAndExpiresAtBefore(
                phoneNumber, LocalDateTime.now()
        );

        // Generate 6-digit OTP
        String otpCode = String.format("%06d", secureRandom.nextInt(1000000));

        OtpVerification otp = new OtpVerification();
        otp.setPhoneNumber(phoneNumber);
        otp.setOtpCode(otpCode);
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(5));

        otpRepository.save(otp);

        // Send OTP via WhatsApp
        twilioService.sendWhatsAppOtp(phoneNumber, otpCode);

        log.info("OTP sent to phone number: {}", phoneNumber);
    }

    @Transactional
    public AuthResponse verifyOtp(VerifyOtpRequest request) {
        OtpVerification otp = otpRepository
                .findByPhoneNumberAndOtpCodeAndExpiresAtAfterAndIsVerifiedFalse(
                        request.getPhoneNumber(),
                        request.getOtpCode(),
                        LocalDateTime.now()
                )
                .orElseThrow(() -> new RuntimeException("Invalid or expired OTP"));

        // Mark OTP as verified
        otp.setIsVerified(true);
        otpRepository.save(otp);

        // Find or create user
        User user = userRepository.findByPhoneNumber(request.getPhoneNumber())
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setPhoneNumber(request.getPhoneNumber());
                    newUser.setName(request.getName());
                    newUser.setRole(request.getRole());
                    return userRepository.save(newUser);
                });

        // Generate JWT token
        String token = jwtService.generateToken(user.getId(), user.getRole().name());

        log.info("User authenticated: {} with role: {}", user.getId(), user.getRole());

        return new AuthResponse(token, user.getId(), user.getRole().name());
    }
}
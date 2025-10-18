package com.mazen.uberclone.user_service.repository;

import com.mazen.uberclone.user_service.entity.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface OtpVerificationRepository extends JpaRepository<OtpVerification, String> {
    Optional<OtpVerification> findByPhoneNumberAndOtpCodeAndExpiresAtAfterAndIsVerifiedFalse(
            String phoneNumber, String otpCode, LocalDateTime currentTime
    );

    void deleteByPhoneNumberAndExpiresAtBefore(String phoneNumber, LocalDateTime currentTime);
}
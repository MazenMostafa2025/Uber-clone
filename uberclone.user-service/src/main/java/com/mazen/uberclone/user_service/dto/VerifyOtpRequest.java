package com.mazen.uberclone.user_service.dto;
import com.mazen.uberclone.user_service.entity.User;
import lombok.Data;

@Data
public class VerifyOtpRequest {
    private String phoneNumber;
    private String otpCode;
    private User.UserRole role;
    private String name;
}
package com.mazen.uberclone.user_service.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TwilioService {

    @Value("${twilio.account-sid}")
    private String accountSid;

    @Value("${twilio.auth-token}")
    private String authToken;

    @Value("${twilio.whatsapp-number}")
    private String whatsappNumber;

    private boolean initialized = false;

    private void initTwilio() {
        if (!initialized) {
            Twilio.init(accountSid, authToken);
            initialized = true;
        }
    }

    public void sendWhatsAppOtp(String toPhoneNumber, String otp) {
        try {
            initTwilio();

            String messageBody = String.format(
                    "Your Uber Clone verification code is: %s\nValid for 5 minutes.",
                    otp
            );

            Message message = Message.creator(
                    new PhoneNumber("whatsapp:" + toPhoneNumber),
                    new PhoneNumber("whatsapp:" + whatsappNumber),
                    messageBody
            ).create();

            log.info("WhatsApp OTP sent successfully. SID: {}", message.getSid());
        } catch (Exception e) {
            log.error("Failed to send WhatsApp OTP: {}", e.getMessage());
            // In development, log the OTP for testing
            log.warn("OTP for {} is: {}", toPhoneNumber, otp);
        }
    }
}
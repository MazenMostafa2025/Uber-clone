package com.mazen.uberclone.event;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent {
    private String recipientId;
    private String phoneNumber;
    private String message;
    private NotificationType type;

    public enum NotificationType {
        RIDE_REQUEST, RIDE_ACCEPTED, RIDE_COMPLETED, OTP
    }
}
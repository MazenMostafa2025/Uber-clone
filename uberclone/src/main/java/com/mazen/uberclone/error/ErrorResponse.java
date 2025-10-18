package com.mazen.uberclone.error;

import java.time.LocalDateTime;

public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private String service;

    public ErrorResponse() {}

    public ErrorResponse(int status, String error, String message, String path, String service) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.service = service;
    }

    // Getters and setters...
}

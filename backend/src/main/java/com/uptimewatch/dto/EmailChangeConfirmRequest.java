package com.uptimewatch.dto;

import jakarta.validation.constraints.NotBlank;

public class EmailChangeConfirmRequest {

    @NotBlank(message = "Verification token is required")
    private String token;

    public EmailChangeConfirmRequest() {
    }

    public EmailChangeConfirmRequest(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}

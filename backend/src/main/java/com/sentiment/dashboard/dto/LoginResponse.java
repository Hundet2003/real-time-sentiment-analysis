package com.sentiment.dashboard.dto;

public class LoginResponse {

    private String token;
    private String role;
    private String username;
    private String email;

    // true when password/credentials were correct but an OTP still needs
    // to be verified before a token is issued
    private boolean otpRequired;

    // true when a Google Sign-In was successful but this is the first time
    // the user has logged in and they still need to complete registration
    private boolean needsRegistration;

    private String message;

    public LoginResponse() {}

    public LoginResponse(String token, String role, String username, String email) {
        this.token = token;
        this.role = role;
        this.username = username;
        this.email = email;
    }

    public static LoginResponse otpRequired(String email, String message) {
        LoginResponse r = new LoginResponse();
        r.email = email;
        r.otpRequired = true;
        r.message = message;
        return r;
    }

    public static LoginResponse needsRegistration(String email, String message) {
        LoginResponse r = new LoginResponse();
        r.email = email;
        r.needsRegistration = true;
        r.message = message;
        return r;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isOtpRequired() {
        return otpRequired;
    }

    public void setOtpRequired(boolean otpRequired) {
        this.otpRequired = otpRequired;
    }

    public boolean isNeedsRegistration() {
        return needsRegistration;
    }

    public void setNeedsRegistration(boolean needsRegistration) {
        this.needsRegistration = needsRegistration;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

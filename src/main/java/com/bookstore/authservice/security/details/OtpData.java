package com.bookstore.authservice.security.details;

public record OtpData(String hashedOtp, Long expiresAt) {}

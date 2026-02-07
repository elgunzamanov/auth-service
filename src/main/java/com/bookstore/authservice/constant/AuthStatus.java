package com.bookstore.authservice.constant;

import lombok.Getter;

@Getter
public enum AuthStatus {
    REGISTERED_VERIFY_EMAIL("You registered successfully. Please check your email to verify your account."),
    OTP_SENT_EMAIL("OTP has been sent to your email. Please verify to complete signin."),
    OTP_VERIFIED_SUCCESS("OTP verified successfully. You are now signed in."),
    SIGNED_OUT_SUCCESS("You’ve signed out successfully.");

    private final String message;

    AuthStatus(String message) {
        this.message = message;
    }
}

package com.bookstore.authservice.constant;

import lombok.Getter;

@Getter
public enum ErrorMessage {
	INVALID_CREDENTIALS("Invalid username or password"),
	INVALID_OTP_CODE("OTP code is invalid"),
	INVALID_TOKEN("Invalid token is received"),
	ACCOUNT_NOT_VERIFIED("Account is not verified"),
	ACCOUNT_DISABLED("Account is disabled"),
	AUTHENTICATION_FAILED("Authentication failed"),
	AUTHORIZATION_FAILED("Authorization failed"),
	ACCESS_DENIED("You do not have permission to access this resource"),
	FAILED_TO_SEND_CONFIRMATION_EMAIL("Failed to send confirmation email"),
	USER_SERVICE_UNAVAILABLE("User service unavailable"),
	VERIFICATION_TOKEN_EXPIRED("Verification token expired"),
	TERMS_NOT_ACCEPTED("User must accept terms and conditions."),
	EMAIL_ALREADY_SIGNED_UP("This email is already signed up."),
	DEFAULT_ROLE_NOT_FOUND("Default role not found."),
	USER_ALREADY_VERIFIED("User already verified.");
	
	private final String message;
	
	ErrorMessage(String message) {
		this.message = message;
	}
}

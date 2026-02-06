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
	ACCESS_DENIED("You do not have permission to access this resource");
	
	private final String message;
	
	ErrorMessage(String message) {
		this.message = message;
	}
}

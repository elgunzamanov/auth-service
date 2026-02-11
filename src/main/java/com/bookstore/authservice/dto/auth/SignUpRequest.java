package com.bookstore.authservice.dto.auth;

public record SignUpRequest(
	String firstName,
	String lastName,
	String email,
	String password,
	Boolean acceptTerms
) {}

package com.bookstore.authservice.dto.auth;

import java.time.LocalDateTime;

public record SignUpResponse(
	String firstName,
	String lastName,
	String email,
	LocalDateTime verificationTokenExpiresAt
) {}

package com.bookstore.authservice.dto.auth;

import java.time.LocalDateTime;

public record VerificationTokenRequest(
	String email,
	String token,
	LocalDateTime expiresAt
) {}

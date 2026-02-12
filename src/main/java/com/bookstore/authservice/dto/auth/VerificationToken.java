package com.bookstore.authservice.dto.auth;

import java.time.LocalDateTime;

public record VerificationToken(
	String email,
	String token,
	LocalDateTime expiresAt
) {}

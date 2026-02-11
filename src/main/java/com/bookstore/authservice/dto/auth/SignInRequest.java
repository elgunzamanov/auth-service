package com.bookstore.authservice.dto.auth;

public record SignInRequest(
	String email,
	String password,
	boolean keepMeSignedIn
) {}

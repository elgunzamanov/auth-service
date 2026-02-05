package com.bookstore.authservice.constant;

import lombok.Getter;
import org.springframework.http.HttpMethod;

import java.util.Set;

@Getter
public enum ApiEndpoint {
	SIGNIN("/api/v1/public/auth/signin", null, HttpMethod.POST),
	TWO_FACTOR_OTP("/api/v1/public/auth/2fa/otp", null, HttpMethod.POST),
	XSRF_TOKEN("/api/v1/public/auth/csrf-token", null, HttpMethod.GET),
	REGISTER("/api/v1/register", null, HttpMethod.POST),
	REGISTER_CONFIRM("/api/v1/register/{token}", null, HttpMethod.PUT),
	UNREGISTER(
		"/api/v1/unregister/{token}",
		Set.of(UserRole.USER.toString(), UserRole.PUBLISHER.toString()),
		HttpMethod.DELETE
	),
	
	SIGNOUT(
		"/api/v1/auth/signout",
		null,
		HttpMethod.POST
	);
	
	private final String path;
	private final Set<String> allowedRoles;
	private final HttpMethod method;
	
	ApiEndpoint(String path, Set<String> allowedRoles, HttpMethod method) {
		this.path = path;
		this.allowedRoles = allowedRoles;
		this.method = method;
	}
}

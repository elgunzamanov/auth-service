package com.bookstore.authservice.constant;

import lombok.Getter;
import org.springframework.http.HttpMethod;

import java.util.Set;

@Getter
public enum ApiEndpoint {
	SIGNIN("/auth/signin", null, HttpMethod.POST),
	TWO_FACTOR_OTP("/auth/2fa/otp", null, HttpMethod.POST),
	XSRF_TOKEN("/auth/csrf-token", null, HttpMethod.GET),
	REGISTER("/auth/register", null, HttpMethod.POST),
	REGISTER_CONFIRM("/auth/register/verify-email", null, HttpMethod.PUT),
	UNREGISTER(
		"/auth/unregister",
		Set.of(UserRole.USER.toString(), UserRole.PUBLISHER.toString()),
		HttpMethod.DELETE
	),
	SIGNOUT(
		"/auth/signout",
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

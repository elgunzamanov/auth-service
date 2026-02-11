package com.bookstore.authservice.constant;

import lombok.Getter;
import org.springframework.http.HttpMethod;

import java.util.Set;

import static com.bookstore.authservice.constant.ApiPath.*;

@Getter
public enum ApiEndpoint {
	SIGNIN(BASE.path("/signin"), null, HttpMethod.POST),
	TWO_FACTOR_OTP(BASE.path("/2fa/otp"), null, HttpMethod.POST),
	XSRF_TOKEN(BASE.path("/csrf-token"), null, HttpMethod.GET),
	SIGN_UP(BASE.path("/signup"), null, HttpMethod.POST),
	SIGN_UP_VERIFICATION(BASE.path("/signup/verify-email"), null, HttpMethod.PUT),
	SIGNOUT(BASE.path("/signout"), Set.of(), HttpMethod.POST),
	DELETE_ACCOUNT(
		BASE.path("/delete-account"),
		Set.of(UserRole.USER, UserRole.PUBLISHER),
		HttpMethod.DELETE
	);
	
	private final String path;
	private final Set<UserRole> allowedRoles;
	private final HttpMethod method;
	
	ApiEndpoint(String path, Set<UserRole> allowedRoles, HttpMethod method) {
		this.path = path;
		this.allowedRoles = allowedRoles;
		this.method = method;
	}
	
	public boolean isPublic() {
		return allowedRoles == null;
	}
	
	public String[] allowedRoleNames() {
		if (allowedRoles == null || allowedRoles.isEmpty()) {
			return new String[0];
		}
		
		return allowedRoles.stream()
			.map(Enum::name)
			.toArray(String[]::new);
	}
}

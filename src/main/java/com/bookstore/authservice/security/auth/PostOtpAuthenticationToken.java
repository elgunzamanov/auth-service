package com.bookstore.authservice.security.auth;

import lombok.Getter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

@Getter
public class PostOtpAuthenticationToken extends UsernamePasswordAuthenticationToken {
	private final boolean otpVerified;
	private final boolean keepMeSignedIn;
	
	public PostOtpAuthenticationToken(
		Object principal,
	   Object credentials,
	   Collection<? extends GrantedAuthority> authorities,
	   boolean otpVerified,
	   boolean keepMeSignedIn
	) {
		super(principal, credentials, authorities);
		this.otpVerified = otpVerified;
		this.keepMeSignedIn = keepMeSignedIn;
	}
}

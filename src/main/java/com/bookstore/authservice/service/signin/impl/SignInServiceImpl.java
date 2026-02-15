package com.bookstore.authservice.service.signin.impl;

import com.bookstore.authservice.config.SecurityProperties;
import com.bookstore.authservice.dto.auth.SignInResponse;
import com.bookstore.authservice.security.details.WebAuthDetails;
import com.bookstore.authservice.service.signin.CookieService;
import com.bookstore.authservice.service.signin.JwtService;
import com.bookstore.authservice.service.signin.SignInService;
import com.bookstore.authservice.service.signin.otp.OtpService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class SignInServiceImpl implements SignInService {
	private final OtpService otpService;
	
	private static final long EXPIRATION_PRE_AUTH_TOKEN = Duration.ofSeconds(63).toMillis();
	private final JwtService jwtService;
	private final SecurityProperties secProps;
	private final CookieService cookieService;
	
	@Override
	public SignInResponse signIn(Authentication auth, HttpServletResponse response) {
		String email = auth.getName();
		issuePreAuthToken(auth, response);
		long ttlSeconds = otpService.sendOtpEmail(email);
		return new SignInResponse(ttlSeconds);
	}
	
	@Override
	public void issuePreAuthToken(Authentication auth, HttpServletResponse response) {
		boolean keepMeSignedIn = auth.getDetails() instanceof WebAuthDetails(boolean meSignedIn) && meSignedIn;
		String jwt = jwtService.generatePreAuthToken(auth, EXPIRATION_PRE_AUTH_TOKEN, keepMeSignedIn);
		String cookieName = secProps.getJwt().getPreAuthToken().getCookieName();
		cookieService.addJwtCookie(response, cookieName, jwt);
	}
}

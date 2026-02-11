package com.bookstore.authservice.service.signin.impl;

import com.bookstore.authservice.config.SecurityProperties;
import com.bookstore.authservice.service.signin.CookieService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CookieServiceImpl implements CookieService {
	private static final String EMPTY_VALUE = "";
	private static final String ROOT_PATH = "/";
	
	private final SecurityProperties secProps;
	
	@Override
	public String getTokenFromCookie(HttpServletRequest request, String cookieName) {
		if (Objects.isNull(request.getCookies())) return null;
		
		return Arrays.stream(request.getCookies())
			.filter(c -> cookieName.equals(c.getName()))
			.map(Cookie::getValue)
			.findFirst()
			.orElse(null);
	}
	
	@Override
	public void addJwtCookie(HttpServletResponse response, String cookieName, String jwt) {
		ResponseCookie cookie = ResponseCookie.from(cookieName, jwt)
			.path(secProps.getJwt().getAccessToken().getPath())
			.secure(secProps.getJwt().getAccessToken().isSecure())
			.httpOnly(secProps.getJwt().getAccessToken().isHttpOnly())
			.sameSite(secProps.getJwt().getAccessToken().getSameSite())
			.domain(secProps.getJwt().getAccessToken().getDomain())
			.build();
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}
	
	@Override
	public void clearPreAuthTokenCookie(HttpServletResponse response) {
		clearCookie(
			response,
			secProps.getJwt().getPreAuthToken().getCookieName(),
			secProps.getJwt().getPreAuthToken().isSecure(),
			true
		);
	}
	
	@Override
	public void clearAccessTokenCookie(HttpServletResponse response) {
		clearCookie(
			response,
			secProps.getJwt().getAccessToken().getCookieName(),
			secProps.getJwt().getAccessToken().isSecure(),
			true
		);
	}
	
	@Override
	public void clearCsrfTokenCookie(HttpServletResponse response) {
		clearCookie(
			response,
			secProps.getCsrf().getCookieName(),
			secProps.getCsrf().isSecure(),
			false
		);
	}
	
	private void clearCookie(HttpServletResponse response, String name, boolean secure, boolean httpOnly) {
		ResponseCookie cookie = ResponseCookie.from(name, EMPTY_VALUE)
			.path(ROOT_PATH)
			.secure(secure)
			.httpOnly(httpOnly)
			.maxAge(0)
			.build();
		
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}
}

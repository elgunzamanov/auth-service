package com.bookstore.authservice.security.filter;

import com.bookstore.authservice.config.SecurityProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;

import java.io.IOException;
import java.util.Objects;

@RequiredArgsConstructor
public class CsrfCookieFilter extends OncePerRequestFilter {
	private final SecurityProperties secProps;
	
	@Override
	protected void doFilterInternal(
		HttpServletRequest request,
		@NonNull HttpServletResponse response,
		@NonNull FilterChain filterChain
	) throws ServletException, IOException {
		CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
		
		if (Objects.nonNull(csrfToken)) {
			String token = csrfToken.getToken();
			Cookie existingCookie = WebUtils.getCookie(request, secProps.getCsrf().getCookieName());
			if (Objects.isNull(existingCookie) || !token.equals(existingCookie.getValue())) {
				ResponseCookie cookie = ResponseCookie.from(secProps.getCsrf().getCookieName(), token)
					.path(secProps.getCsrf().getPath())
					.secure(secProps.getCsrf().isSecure())
					.httpOnly(secProps.getCsrf().isHttpOnly())
					.sameSite(secProps.getCsrf().getSameSite())
					.build();
				
				response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
			}
		}
		
		filterChain.doFilter(request, response);
	}
}

package com.bookstore.authservice.security.filter;

import com.bookstore.authservice.config.SecurityProperties;
import com.bookstore.authservice.constant.ApiEndpoint;
import com.bookstore.authservice.constant.ErrorMessage;
import com.bookstore.authservice.security.auth.PreAuthAuthenticationToken;
import com.bookstore.authservice.service.signin.CookieService;
import com.bookstore.authservice.service.signin.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class PreAuthTokenValidatorFilter extends OncePerRequestFilter {
	private final JwtService jwtService;
	private final SecurityProperties secProps;
	private final CookieService cookieService;
	
	@Override
	protected void doFilterInternal(
		@NonNull HttpServletRequest request,
		@NonNull HttpServletResponse response,
		@NonNull FilterChain filterChain
	) throws ServletException, IOException {
		String preAuthToken = cookieService.getTokenFromCookie(request,
			secProps.getJwt().getPreAuthToken().getCookieName()
		);
		
		if (Objects.nonNull(preAuthToken)) {
			try {
				if (jwtService.isTokenValid(preAuthToken)) {
					String username = jwtService.parseUsername(preAuthToken);
					boolean otpVerified = jwtService.parseOtpVerified(preAuthToken);
					boolean keepMeSignedIn = jwtService.parseKeepMeSignedIn(preAuthToken);
					
					Authentication auth = new PreAuthAuthenticationToken(
						username,
						Collections.singletonList(new SimpleGrantedAuthority("ROLE_PRE_AUTH")),
						otpVerified,
						keepMeSignedIn
					);
					
					SecurityContextHolder.getContext().setAuthentication(auth);
				} else {
					cookieService.clearPreAuthTokenCookie(response);
				}
			} catch (Exception ex) {
				SecurityContextHolder.clearContext();
				cookieService.clearPreAuthTokenCookie(response);
				response.sendError(HttpServletResponse.SC_UNAUTHORIZED, ErrorMessage.INVALID_TOKEN.getMessage());
				return;
			}
		}
		
		filterChain.doFilter(request, response);
	}
	
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return !(
			HttpMethod.POST.name().equalsIgnoreCase(request.getMethod()) &&
				ApiEndpoint.TWO_FACTOR_OTP.getPath().equals(request.getServletPath())
		);
	}
}

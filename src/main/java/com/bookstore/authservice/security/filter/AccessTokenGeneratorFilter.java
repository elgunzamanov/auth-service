package com.bookstore.authservice.security.filter;

import com.bookstore.authservice.config.SecurityProperties;
import com.bookstore.authservice.constant.ApiEndpoint;
import com.bookstore.authservice.security.auth.PostOtpAuthenticationToken;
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
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AccessTokenGeneratorFilter extends OncePerRequestFilter {
	private static final long EXPIRATION_DEFAULT = Duration.ofHours(1).toMillis();
	private static final long EXPIRATION_KEEP_ME_SIGNED_IN = Duration.ofDays(7).toMillis();
	
	private final JwtService jwtService;
	private final CookieService cookieService;
	private final SecurityProperties secProps;
	
	@Override
	protected void doFilterInternal(
		@NonNull HttpServletRequest request,
		@NonNull HttpServletResponse response,
		@NonNull FilterChain filterChain
	) throws ServletException, IOException {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		
		if (authentication instanceof PostOtpAuthenticationToken fullAuth && authentication.isAuthenticated()) {
			if (fullAuth.isOtpVerified()) {
				String accessToken = jwtService.generateAccessToken(
					fullAuth,
					fullAuth.isKeepMeSignedIn() ? EXPIRATION_KEEP_ME_SIGNED_IN : EXPIRATION_DEFAULT,
					getAuthorities(fullAuth)
				);
				
				cookieService.addJwtCookie(
					response,
					secProps.getJwt().getAccessToken().getCookieName(),
					accessToken
				);
			}
		}
		
		filterChain.doFilter(request, response);
	}
	
	private String getAuthorities(Authentication authentication) {
		return authentication.getAuthorities().stream()
			.map(GrantedAuthority::getAuthority)
			.collect(Collectors.joining(","));
	}
	
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return !(
			HttpMethod.POST.name().equalsIgnoreCase(request.getMethod()) &&
				ApiEndpoint.TWO_FACTOR_OTP.getPath().equals(request.getServletPath())
		);
	}
}

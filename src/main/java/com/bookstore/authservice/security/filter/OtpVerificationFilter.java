package com.bookstore.authservice.security.filter;

import com.bookstore.authservice.constant.ApiEndpoint;
import com.bookstore.authservice.constant.ErrorMessage;
import com.bookstore.authservice.security.auth.PostOtpAuthenticationToken;
import com.bookstore.authservice.security.auth.PreAuthAuthenticationToken;
import com.bookstore.authservice.service.signin.CookieService;
import com.bookstore.authservice.service.signin.otp.OtpService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OtpVerificationFilter extends OncePerRequestFilter {
	private final ObjectMapper objectMapper = new ObjectMapper();
	private final OtpService otpService;
	private final UserDetailsService userDetailsService;
	private final CookieService cookieService;

	@Override
	protected void doFilterInternal(
		@NonNull HttpServletRequest request,
		@NonNull HttpServletResponse response,
		@NonNull FilterChain filterChain
	) throws ServletException, IOException {
		Map<String, String> credentials = objectMapper.readValue(
			request.getInputStream(),
			new TypeReference<>() {}
		);
		String otp = credentials.get("otp");
		
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication instanceof PreAuthAuthenticationToken preAuth) {
			String email = preAuth.getName();
			
			if (otpService.verifyOtp(email, otp)) {
				UserDetails userDetails = userDetailsService.loadUserByUsername(email);
				
				Authentication fullAuth = new PostOtpAuthenticationToken(
					userDetails,
					null,
					userDetails.getAuthorities(),
					true,
					preAuth.isKeepMeSignedIn()
				);
				
				SecurityContextHolder.getContext().setAuthentication(fullAuth);
				cookieService.clearPreAuthTokenCookie(response);
				filterChain.doFilter(request, response);
				return;
			}
		}
		
		response.setContentType("application/json");
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		new ObjectMapper().writeValue(
			response.getWriter(),
			Map.of("message", ErrorMessage.INVALID_OTP_CODE.getMessage())
		);
	}
	
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return !(
			HttpMethod.POST.name().equalsIgnoreCase(request.getMethod()) &&
				ApiEndpoint.TWO_FACTOR_OTP.getPath().equals(request.getServletPath())
		);
	}
}

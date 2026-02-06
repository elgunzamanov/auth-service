package com.bookstore.authservice.security.filter;

import com.bookstore.authservice.constant.ApiEndpoint;
import com.bookstore.authservice.exception.JsonAuthenticationEntryPoint;
import com.bookstore.authservice.security.details.WebAuthDetails;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;

@RequiredArgsConstructor
@Component
public class JsonUsernamePasswordAuthenticationFilter extends OncePerRequestFilter {
	private final AuthenticationManager authenticationManager;
	private final JsonAuthenticationEntryPoint authenticationEntryPoint;
	private final ObjectMapper objectMapper;
	
	@Override
	protected void doFilterInternal(
		@NonNull HttpServletRequest request,
		@NonNull HttpServletResponse response,
		@NonNull FilterChain filterChain
	) throws ServletException, IOException {
		try {
			Map<String, String> credentials = objectMapper.readValue(
				request.getInputStream(),
				new TypeReference<>() {}
			);
			
			String username = credentials.get("username");
			String password = credentials.get("password");
			boolean keepMeSignedIn = Boolean.parseBoolean(credentials.get("keepMeSignedIn"));
			
			WebAuthDetails details = new WebAuthDetails(keepMeSignedIn);
			UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(username, password);
			token.setDetails(details);
			
			Authentication authentication = authenticationManager.authenticate(token);
			SecurityContextHolder.getContext().setAuthentication(authentication);
			
			filterChain.doFilter(request, response);
		} catch (AuthenticationException ex) {
			authenticationEntryPoint.commence(request, response, ex);
		}
	}
	
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return !(
			HttpMethod.POST.name().equalsIgnoreCase(request.getMethod()) &&
				ApiEndpoint.SIGNIN.getPath().equals(request.getServletPath())
		);
	}
}

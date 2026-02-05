package com.bookstore.authservice.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;
import java.time.LocalDateTime;

public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {
	@Override
	public void commence(
		HttpServletRequest request,
		HttpServletResponse response,
		@NonNull AuthenticationException exception
	) throws IOException {
		LocalDateTime currentTimeStamp = LocalDateTime.now();
		String message = exception.getMessage() == null
			? exception.getMessage()
			: "Invalid username or password";
		String path = request.getRequestURI();
		
		response.setHeader("book-store-error-reason", "Authentication failed");
		response.setStatus(HttpStatus.UNAUTHORIZED.value());
		response.setContentType("application/json;charset=UTF-8");
		
		String jsonResponse = String.format(
			"{" +
				"\"timestamp\": \"%s\"," +
				"\"status\": %d," +
				"\"error\": \"%s\"," +
				"\"message\": \"%s\"," +
				"\"path\": \"%s\"" +
			"}",
			currentTimeStamp,
			HttpStatus.UNAUTHORIZED.value(),
			HttpStatus.UNAUTHORIZED.getReasonPhrase(),
			message,
			path
		);
		response.getWriter().write(jsonResponse);
		response.getWriter().flush();
	}
}

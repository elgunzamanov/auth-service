package com.bookstore.authservice.exception;

import com.bookstore.authservice.constant.ErrorMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {
	@Override
	public void commence(
		HttpServletRequest request,
		HttpServletResponse response,
		@NonNull AuthenticationException exception
	) throws IOException {
		String message = exception.getMessage() != null
			? exception.getMessage()
			: ErrorMessage.INVALID_CREDENTIALS.getMessage();
		
		response.setHeader("book-store-error-reason", ErrorMessage.AUTHENTICATION_FAILED.getMessage());
		response.setStatus(HttpStatus.UNAUTHORIZED.value());
		response.setContentType("application/json;charset=UTF-8");
		
		String jsonResponse = String.format(
			"{ " +
				"\"timestamp\": \"%s\", " +
				"\"status\": %d, " +
				"\"error\": \"%s\", " +
				"\"message\": \"%s\", " +
				"\"path\": \"%s\" " +
			"}",
			LocalDateTime.now(),
			HttpStatus.UNAUTHORIZED.value(),
			HttpStatus.UNAUTHORIZED.getReasonPhrase(),
			message.replace("\"", "\\\""),
			request.getRequestURI()
		);
		
		response.getWriter().write(jsonResponse);
		response.getWriter().flush();
	}
}

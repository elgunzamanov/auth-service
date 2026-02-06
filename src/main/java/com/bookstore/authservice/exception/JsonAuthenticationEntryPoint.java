package com.bookstore.authservice.exception;

import com.bookstore.authservice.constant.ErrorMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {
	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
	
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
		
		ErrorResponse errorResponse = new ErrorResponse(
			LocalDateTime.now().format(formatter),
			HttpStatus.UNAUTHORIZED.value(),
			HttpStatus.UNAUTHORIZED.getReasonPhrase(),
			message,
			request.getRequestURI()
		);
		
		OBJECT_MAPPER.writeValue(response.getOutputStream(), errorResponse);
	}
}

package com.bookstore.authservice.exception;

import com.bookstore.authservice.constant.ErrorMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RequiredArgsConstructor
public class JsonAccessDeniedHandler implements AccessDeniedHandler {
	private final ObjectMapper objectMapper;
	
	@Override
	public void handle(
		HttpServletRequest request,
		HttpServletResponse response,
		@NonNull AccessDeniedException exception
	) throws IOException {
		response.setHeader("book-store-denied-reason", ErrorMessage.AUTHORIZATION_FAILED.getMessage());
		response.setStatus(HttpStatus.FORBIDDEN.value());
		response.setContentType("application/json;charset=UTF-8");
		
		ErrorResponse errorResponse = new ErrorResponse(
			LocalDateTime.now().format(formatter),
			HttpStatus.FORBIDDEN.value(),
			HttpStatus.FORBIDDEN.getReasonPhrase(),
			ErrorMessage.ACCESS_DENIED.getMessage(),
			request.getRequestURI()
		);
		
		OBJECT_MAPPER.writeValue(response.getOutputStream(), errorResponse);
	}
}

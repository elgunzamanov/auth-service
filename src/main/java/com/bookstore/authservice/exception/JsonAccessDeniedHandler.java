package com.bookstore.authservice.exception;

import com.bookstore.authservice.constant.ErrorMessage;
import com.bookstore.authservice.dto.common.ErrorResponse;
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

@RequiredArgsConstructor
public class JsonAccessDeniedHandler implements AccessDeniedHandler {
	private final ObjectMapper objectMapper;
	
	@Override
	public void handle(
		HttpServletRequest request,
		HttpServletResponse response,
		@NonNull AccessDeniedException exception
	) throws IOException {
		response.setHeader("X-Book-Store-Denied-Reason", ErrorMessage.AUTHORIZATION_FAILED.getMessage());
		response.setStatus(HttpStatus.FORBIDDEN.value());
		response.setContentType("application/json;charset=UTF-8");
		
		ErrorResponse errorResponse = ErrorResponse.builder()
			.path(request.getRequestURI())
			.status(HttpStatus.FORBIDDEN.value())
			.message(ErrorMessage.AUTHORIZATION_FAILED.getMessage())
			.time(LocalDateTime.now())
			.build();
		
		if (!response.isCommitted()) {
			objectMapper.writeValue(response.getOutputStream(), errorResponse);
		}
	}
}

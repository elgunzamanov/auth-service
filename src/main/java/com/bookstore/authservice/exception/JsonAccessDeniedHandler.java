package com.bookstore.authservice.exception;

import com.bookstore.authservice.constant.ErrorMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;
import java.time.LocalDateTime;

public class JsonAccessDeniedHandler implements AccessDeniedHandler {
	@Override
	public void handle(
		HttpServletRequest request,
		HttpServletResponse response,
		@NonNull AccessDeniedException exception
	) throws IOException {
		response.setHeader("book-store-denied-reason", ErrorMessage.AUTHORIZATION_FAILED.getMessage());
		response.setStatus(HttpStatus.FORBIDDEN.value());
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
			HttpStatus.FORBIDDEN.value(),
			HttpStatus.FORBIDDEN.getReasonPhrase(),
			ErrorMessage.ACCESS_DENIED.getMessage().replace("\"", "\\\""),
			request.getRequestURI()
		);
		
		response.getWriter().write(jsonResponse);
		response.getWriter().flush();
	}
}

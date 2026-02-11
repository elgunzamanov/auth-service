package com.bookstore.authservice.exception;

import com.bookstore.authservice.dto.common.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
	@ExceptionHandler(VerificationTokenExpiredException.class)
	public ResponseEntity<ErrorResponse> handleVerificationTokenExpiredException(VerificationTokenExpiredException ex, WebRequest request) {
		return buildErrorResponse(ex, HttpStatus.BAD_REQUEST, request);
	}
	
	@ExceptionHandler(NotAcceptedTermsException.class)
	public ResponseEntity<ErrorResponse> handleNotAcceptedTermsException(NotAcceptedTermsException ex, WebRequest request) {
		return buildErrorResponse(ex, HttpStatus.BAD_REQUEST, request);
	}
	
	@ExceptionHandler(UserAlreadyExistsException.class)
	public ResponseEntity<ErrorResponse> handleUserAlreadyExistsException(UserAlreadyExistsException ex, WebRequest request) {
		return buildErrorResponse(ex, HttpStatus.CONFLICT, request);
	}
	
	@ExceptionHandler(RoleNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleRoleNotFoundException(RoleNotFoundException ex, WebRequest request) {
		return buildErrorResponse(ex, HttpStatus.NOT_FOUND, request);
	}
	
	private ResponseEntity<ErrorResponse> buildErrorResponse(
		Exception ex,
		HttpStatus status,
		WebRequest request
	) {
		ErrorResponse errorResponse = ErrorResponse.builder()
			.path(request.getDescription(false))
			.status(status.value())
			.message(ex.getMessage())
			.time(LocalDateTime.now())
			.build();
		
		return new ResponseEntity<>(errorResponse, status);
	}
}

package com.bookstore.authservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class NotAcceptedTermsException extends RuntimeException {
	public NotAcceptedTermsException(String message) {
		super(message);
	}
}

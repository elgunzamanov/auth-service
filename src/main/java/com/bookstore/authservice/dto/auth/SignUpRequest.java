package com.bookstore.authservice.dto.auth;

import jakarta.validation.constraints.*;

public record SignUpRequest(
	@NotBlank(message = "First name is required.")
	@Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters.")
	String firstName,

	@NotBlank(message = "Last name is required.")
	@Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters.")
	String lastName,

	@NotBlank(message = "Email is required.")
	@Email(message = "Email format is invalid.")
	@Size(max = 150, message = "Email must not exceed 150 characters.")
	String email,
	
	@NotBlank(message = "Password is required.")
	@Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters.")
	@Pattern(
		regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&]).+$",
		message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character (@$!%*?&)."
	)
	@Pattern(
		regexp = "^(?!.*\\s).*$",
		message = "Password must not contain spaces."
	)
	String password,

	@AssertTrue(message = "You must accept Terms and Conditions.")
	Boolean acceptTerms
) {}

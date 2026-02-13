package com.bookstore.authservice.service.signup;

import com.bookstore.authservice.dto.auth.SignUpRequest;
import com.bookstore.authservice.dto.auth.SignUpResponse;
import com.bookstore.authservice.exception.VerificationTokenExpiredException;

/**
 * Service interface for handling user sign-up and email verification processes.
 */
public interface SignUpService {
	/**
	 * Registers a new user with the provided sign-up information.
	 *
	 * @param signUpRequest the data required to create a new user account
	 * @throws IllegalArgumentException if the sign-up request is invalid or email is already in use
	 */
	void signUp(SignUpRequest signUpRequest);
	
	/**
	 * Sends a verification email to the user after successful registration.
	 *
	 * @param signUpResponse the response object containing user details
	 * @param templatePath   the path to the email template to be used
	 * @param token          the verification token to include in the email
	 */
	void sendVerificationEmail(SignUpResponse signUpResponse, String templatePath, String token);
	
	/**
	 * Verifies the user's email using the provided verification token.
	 *
	 * @param verificationToken the token sent to the user's email for verification
	 * @throws VerificationTokenExpiredException if the token is expired
	 * @throws IllegalArgumentException          if the token is invalid
	 */
	void verifyEmail(String verificationToken);
}

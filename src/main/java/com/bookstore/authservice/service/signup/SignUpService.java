package com.bookstore.authservice.service.signup;

import com.bookstore.authservice.dto.auth.SignUpRequest;
import com.bookstore.authservice.dto.auth.SignUpResponse;

public interface SignUpService {
	void signUp(SignUpRequest signUpRequest);
	
	void sendConfirmationEmail(SignUpResponse signUpResponse, String templatePath, String token);
	
	void verifyEmail(String verificationToken);
}

package com.bookstore.authservice.service.signup.impl;

import com.bookstore.authservice.dto.auth.SignUpRequest;
import com.bookstore.authservice.dto.auth.SignUpResponse;
import com.bookstore.authservice.dto.auth.VerificationTokenRequest;
import com.bookstore.authservice.exception.NotAcceptedTermsException;
import com.bookstore.authservice.exception.RoleNotFoundException;
import com.bookstore.authservice.exception.UserAlreadyExistsException;
import com.bookstore.authservice.exception.VerificationTokenExpiredException;
import com.bookstore.authservice.service.client.UserFeignClient;
import com.bookstore.authservice.service.common.impl.EmailService;
import com.bookstore.authservice.service.signup.SignUpService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.apache.hc.core5.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

import static com.bookstore.authservice.constant.ErrorMessage.*;

@Service
@RequiredArgsConstructor
public class SignUpServiceImpl implements SignUpService {
	private final UserFeignClient userFeignClient;
	private final EmailService emailService;
	
	@Override
	public void signUp(SignUpRequest signUpRequest) {
		try {
			SignUpResponse signUpResponse = userFeignClient.createUser(signUpRequest);
			
			String token = UUID.randomUUID().toString();
			LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);
			
			userFeignClient.updateVerificationToken(
				new VerificationTokenRequest(signUpResponse.email(), token, expiresAt)
			);
			
			sendConfirmationEmail(signUpResponse, "templates/user-registration.html", token);
		} catch (FeignException feignEx) {
			switch (feignEx.status()) {
				case HttpStatus.SC_BAD_REQUEST:
					throw new NotAcceptedTermsException(TERMS_NOT_ACCEPTED.getMessage());
				case HttpStatus.SC_CONFLICT:
					throw new UserAlreadyExistsException(EMAIL_ALREADY_SIGNED_UP.getMessage());
				case HttpStatus.SC_NOT_FOUND:
					throw new RoleNotFoundException(DEFAULT_ROLE_NOT_FOUND.getMessage());
			}
		} catch (Exception ex) {
			throw new RuntimeException("Signup failed due to internal error", ex);
		}
	}
	
	@Override
	@Async
	public void sendConfirmationEmail(SignUpResponse signUpResponse, String templatePath, String token) {
		emailService.send(
			signUpResponse.email(),
			"Confirm your Email",
			emailService.loadUserRegistrationTemplate(
				templatePath,
				token,
				signUpResponse.firstName(),
				signUpResponse.lastName()
			)
		);
	}
	
	@Override
	public void verifyEmail(String verificationToken) {
		SignUpResponse signUpResponse = userFeignClient.getUserByVerificationToken(verificationToken);

		if (signUpResponse.verificationTokenExpiresAt().isBefore(LocalDateTime.now())) {
			throw new VerificationTokenExpiredException(VERIFICATION_TOKEN_EXPIRED.getMessage());
		}

		userFeignClient.markUserAsVerified(signUpResponse.email());
	}
}

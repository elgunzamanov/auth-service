package com.bookstore.authservice.service.signup.impl;

import com.bookstore.authservice.dto.auth.SignUpRequest;
import com.bookstore.authservice.dto.auth.SignUpResponse;
import com.bookstore.authservice.dto.auth.VerificationToken;
import com.bookstore.authservice.exception.NotAcceptedTermsException;
import com.bookstore.authservice.exception.RoleNotFoundException;
import com.bookstore.authservice.exception.UserAlreadyExistsException;
import com.bookstore.authservice.exception.VerificationTokenExpiredException;
import com.bookstore.authservice.service.client.UserFeignClient;
import com.bookstore.authservice.service.common.impl.EmailService;
import com.bookstore.authservice.service.signup.SignUpService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

import static com.bookstore.authservice.constant.ErrorMessage.*;

@Slf4j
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
				new VerificationToken(signUpResponse.email(), token, expiresAt)
			);
			
			sendVerificationEmail(signUpResponse, "templates/user-registration.html", token);
		} catch (FeignException feignEx) {
			if (feignEx.status() == HttpStatus.BAD_REQUEST.value()) {
				throw new NotAcceptedTermsException(TERMS_NOT_ACCEPTED.getMessage());
			} else if (feignEx.status() == HttpStatus.CONFLICT.value()) {
				throw new UserAlreadyExistsException(EMAIL_ALREADY_SIGNED_UP.getMessage());
			} else if (feignEx.status() == HttpStatus.NOT_FOUND.value()) {
				throw new RoleNotFoundException(DEFAULT_ROLE_NOT_FOUND.getMessage());
			}
		} catch (Exception ex) {
			throw new RuntimeException("Signup failed due to internal error", ex);
		}
	}
	
	@Override
	public void sendVerificationEmail(SignUpResponse signUpResponse, String templatePath, String token) {
		emailService.send(
			signUpResponse.email(),
			"Verify your Email",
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

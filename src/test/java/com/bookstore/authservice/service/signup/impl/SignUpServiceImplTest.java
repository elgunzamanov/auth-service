package com.bookstore.authservice.service.signup.impl;

import com.bookstore.authservice.dto.auth.SignUpRequest;
import com.bookstore.authservice.dto.auth.SignUpResponse;
import com.bookstore.authservice.exception.UserAlreadyExistsException;
import com.bookstore.authservice.exception.VerificationTokenExpiredException;
import com.bookstore.authservice.service.client.UserFeignClient;
import com.bookstore.authservice.service.common.impl.EmailService;
import feign.FeignException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SignUpServiceImplTest {
	@Mock
	private UserFeignClient userFeignClient;
	
	@Mock
	private EmailService emailService;
	
	@InjectMocks
	private SignUpServiceImpl signUpService;
	
	@Test
	@DisplayName("Uğurlu signUp zamanı email göndərilməli və token yadda saxlanmalıdır")
	void signUp_shouldSucceed() {
		SignUpRequest request = new SignUpRequest("Ali", "Aliyev", "ali@test.com", "pass123", true);
		SignUpResponse response = new SignUpResponse("Ali", "Aliyev", "ali@test.com", LocalDateTime.now().plusHours(24));
		
		when(userFeignClient.createUser(any(SignUpRequest.class))).thenReturn(response);
		when(emailService.loadUserRegistrationTemplate(anyString(), anyString(), anyString(), anyString()))
			.thenReturn("Email Body");
		
		signUpService.signUp(request);
		
		verify(userFeignClient).createUser(request);
		verify(userFeignClient).updateVerificationToken(argThat(token ->
			token.email().equals("ali@test.com") && token.token() != null
		));
		verify(emailService).send(eq("ali@test.com"), anyString(), eq("Email Body"));
	}
	
	@Test
	@DisplayName("Tokenin vaxtı keçibsə VerificationTokenExpiredException atmalıdır")
	void verifyEmail_shouldThrowException_whenTokenIsExpired() {
		String token = "expired-token";
		SignUpResponse expiredResponse = new SignUpResponse(
			"Ali", "Aliyev", "ali@test.com",
			LocalDateTime.now().minusMinutes(1)
		);
		
		when(userFeignClient.getUserByVerificationToken(token)).thenReturn(expiredResponse);
		
		assertThrows(VerificationTokenExpiredException.class, () -> signUpService.verifyEmail(token));
		verify(userFeignClient, never()).markUserAsVerified(anyString());
	}
	
	@Test
	@DisplayName("Valid token ilə email təsdiqlənməlidir")
	void verifyEmail_shouldSucceed_withValidToken() {
		String token = "valid-token";
		SignUpResponse validResponse = new SignUpResponse(
			"Ali", "Aliyev", "ali@test.com",
			LocalDateTime.now().plusHours(1)
		);
		
		when(userFeignClient.getUserByVerificationToken(token)).thenReturn(validResponse);
		
		signUpService.verifyEmail(token);
		
		verify(userFeignClient).markUserAsVerified("ali@test.com");
	}
	
	@Test
	@DisplayName("Conflict (409) xətası zamanı UserAlreadyExistsException atmalıdır")
	void signUp_shouldThrowUserAlreadyExists_onFeignConflict() {
		FeignException feignEx = mock(FeignException.class);
		when(feignEx.status()).thenReturn(409);
		when(userFeignClient.createUser(any())).thenThrow(feignEx);
		
		assertThrows(UserAlreadyExistsException.class, () -> signUpService.signUp(mock(SignUpRequest.class)));
	}
}

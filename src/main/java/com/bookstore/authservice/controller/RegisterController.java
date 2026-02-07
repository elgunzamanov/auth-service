package com.bookstore.authservice.controller;

import com.bookstore.authservice.constant.AuthStatus;
import com.bookstore.authservice.constant.ErrorMessage;
import com.bookstore.authservice.dto.RegisterRequestDto;
import com.bookstore.authservice.dto.RegisterResponseDto;
import com.bookstore.authservice.dto.common.SuccessResponse;
import com.bookstore.authservice.service.client.UserFeignClient;
import com.bookstore.authservice.service.common.EmailService;
import feign.FeignException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RequiredArgsConstructor
@RestController
@RequestMapping(
	path = "/api/v1",
	produces = {MediaType.APPLICATION_JSON_VALUE}
)
@Validated
public class RegisterController {
	private final UserFeignClient userFeignClient;
	private final EmailService emailService;

	@PostMapping("/public/register")
	public ResponseEntity<SuccessResponse<Void>> registerUser(
		@Valid @RequestBody RegisterRequestDto registerRequestDto
	) {
		RegisterResponseDto registerResponseDto;
		try {
			registerResponseDto = Objects
				.requireNonNull(userFeignClient.createUser(registerRequestDto).getBody()).getData();
		} catch (FeignException.NotFound | NullPointerException ex) {
			throw new BadCredentialsException(ErrorMessage.INVALID_CREDENTIALS.getMessage());
		}

		emailService.sendEmail(
			registerResponseDto.getEmail(),
			"Confirm your Account",
			emailService.loadUserRegistrationTemplate("templates/user-registration.html")
		);
		
		SuccessResponse<Void> successResponse = SuccessResponse.<Void>builder()
			.status(HttpStatus.CREATED.value())
			.message(AuthStatus.REGISTERED_VERIFY_EMAIL.getMessage())
			.build();
		
		return ResponseEntity.status(HttpStatus.CREATED).body(successResponse);
	}
	
	// Step 2: Email verification
	//@PatchMapping("/public/register/verify/{token}")
	//public ResponseEntity<Response<Void>> verifyEmail(@PathVariable String token) {
	//	userService.verifyEmail(token);
	//
	//	Response<Void> response = Response.<Void>builder()
	//		.status(HttpStatus.OK.value())
	//		.message("Email verified successfully. You can now log in.")
	//		.build();
	//
	//	return ResponseEntity.status(HttpStatus.OK).body(response);
	//}
}

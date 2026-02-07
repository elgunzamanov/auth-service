package com.bookstore.authservice.controller;

import com.bookstore.authservice.constant.ErrorMessage;
import com.bookstore.authservice.dto.UserRegisterDto;
import com.bookstore.authservice.dto.common.ResponseDto;
import com.bookstore.authservice.service.client.UserFeignClient;
import com.bookstore.authservice.service.common.EmailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.loadbalancer.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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
	public ResponseEntity<Response<Void>> registerUser(
		@Valid @RequestBody UserRegisterDto userRegisterDto
	) {
		ResponseDto responseDto;
		try {
			responseDto = userFeignClient.createUser(userRegisterDto).getBody();
		} catch (feign.FeignException.NotFound ex) {
			throw new BadCredentialsException(ErrorMessage.INVALID_CREDENTIALS.getMessage());
		}
		
		emailService.sendEmail(
			userRegisterDto.getEmail(),
			"Confirm your Account",
			emailService.loadUserRegistrationTemplate("templates/user-registration.html")
		);
		
		Response<Void> response = Response.<Void>builder()
			.status(HttpStatus.CREATED.value())
			.message("You registered successfully. Please check your email to verify your account.")
			.build();
		
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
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

package com.bookstore.authservice.controller;

import com.bookstore.authservice.constant.AuthStatus;
import com.bookstore.authservice.dto.auth.SignUpRequest;
import com.bookstore.authservice.dto.common.SuccessResponse;
import com.bookstore.authservice.service.signup.SignUpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping(
	path = "/auth",
	produces = {MediaType.APPLICATION_JSON_VALUE}
)
@Validated
public class SignUpController {
	private final SignUpService signUpService;
	
	@PostMapping("/signup")
	public ResponseEntity<SuccessResponse<Void>> signUpUser(
		@Valid @RequestBody SignUpRequest signUpRequest
	) {
		signUpService.signUp(signUpRequest);
		
		SuccessResponse<Void> successResponse = SuccessResponse.<Void>builder()
			.status(HttpStatus.CREATED.value())
			.message(AuthStatus.SIGNED_UP_VERIFY_EMAIL.getMessage())
			.build();
		
		return ResponseEntity.status(HttpStatus.CREATED).body(successResponse);
	}
	
	@PutMapping("/signup/verify-email")
	public ResponseEntity<SuccessResponse<Void>> verifyEmail(
		@RequestParam("token") String token
	) {
		signUpService.verifyEmail(token);

		SuccessResponse<Void> successResponse = SuccessResponse.<Void>builder()
			.status(HttpStatus.OK.value())
			.message(AuthStatus.EMAIL_VERIFIED_SUCCESS.getMessage())
			.build();

		return ResponseEntity.status(HttpStatus.OK).body(successResponse);
	}
}

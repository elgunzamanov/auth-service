package com.bookstore.authservice.controller;

import com.bookstore.authservice.constant.AuthStatus;
import com.bookstore.authservice.dto.auth.SignInResponse;
import com.bookstore.authservice.dto.common.SuccessResponse;
import com.bookstore.authservice.service.signin.CookieService;
import com.bookstore.authservice.service.signin.SignInService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(
	path = "/auth",
	produces = {MediaType.APPLICATION_JSON_VALUE}
)
public class SignInController {
	private final CookieService cookieService;
	private final SignInService signInService;
	
	@PostMapping("/signin")
	public ResponseEntity<SuccessResponse<SignInResponse>> signin(HttpServletResponse response, Authentication auth) {
		SignInResponse data = signInService.signIn(auth, response);
		
		SuccessResponse<SignInResponse> successResponse = SuccessResponse.<SignInResponse>builder()
			.status(HttpStatus.OK.value())
			.message(AuthStatus.OTP_SENT_EMAIL.getMessage())
			.data(data)
			.build();
		
		return ResponseEntity.ok(successResponse);
	}
	
	@PostMapping("/2fa/otp")
	public ResponseEntity<SuccessResponse<Void>> verifyOtp(HttpServletResponse response) {
		cookieService.clearPreAuthTokenCookie(response);
		
		SuccessResponse<Void> successResponse = SuccessResponse.<Void>builder()
			.status(HttpStatus.OK.value())
			.message(AuthStatus.OTP_VERIFIED_SUCCESS.getMessage())
			.build();
		
		return ResponseEntity.status(HttpStatus.OK).body(successResponse);
	}
	
	@GetMapping("/csrf-token")
	public ResponseEntity<SuccessResponse<Void>> triggerCsrfToken() {
		SuccessResponse<Void> successResponse = SuccessResponse.<Void>builder()
			.status(HttpStatus.OK.value())
			.build();
		
		return ResponseEntity.status(HttpStatus.OK).body(successResponse);
	}
	
	@PostMapping("/signout")
	public ResponseEntity<SuccessResponse<Void>> signout(HttpServletResponse response) {
		cookieService.clearAccessTokenCookie(response);
		cookieService.clearCsrfTokenCookie(response);
		
		SuccessResponse<Void> successResponse = SuccessResponse.<Void>builder()
			.status(HttpStatus.OK.value())
			.message(AuthStatus.SIGNED_OUT_SUCCESS.getMessage())
			.build();
		
		return ResponseEntity.status(HttpStatus.OK).body(successResponse);
	}
}

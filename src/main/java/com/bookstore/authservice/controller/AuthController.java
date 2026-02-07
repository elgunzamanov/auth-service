package com.bookstore.authservice.controller;

import com.bookstore.authservice.constant.AuthStatus;
import com.bookstore.authservice.dto.common.SuccessResponse;
import com.bookstore.authservice.service.auth.AuthService;
import com.bookstore.authservice.service.auth.CookieService;
import com.bookstore.authservice.service.auth.otp.OtpService;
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

import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping(
	path = "/api/v1",
	produces = {MediaType.APPLICATION_JSON_VALUE}
)
public class AuthController {
	private final OtpService otpService;
	private final CookieService cookieService;
	private final AuthService authService;
	
	@PostMapping("/public/auth/signin")
	public ResponseEntity<SuccessResponse<Map<String, String>>> signin(HttpServletResponse response, Authentication auth) {
		String email = auth.getName();
		authService.issuePreAuthToken(auth, response);
		String expiresAt = otpService.sendOtpEmail(email);
		
		Map<String, String> data = Map.of("expiresAt", expiresAt);
		
		SuccessResponse<Map<String, String>> successResponse = SuccessResponse.<Map<String, String>>builder()
			.status(HttpStatus.OK.value())
			.message(AuthStatus.OTP_SENT_EMAIL.getMessage())
			.data(data)
			.build();
		
		return ResponseEntity.status(HttpStatus.OK).body(successResponse);
	}
	
	@PostMapping("/public/auth/2fa/otp")
	public ResponseEntity<SuccessResponse<Void>> verifyOtp(HttpServletResponse response) {
		cookieService.clearPreAuthTokenCookie(response);
		
		SuccessResponse<Void> successResponse = SuccessResponse.<Void>builder()
			.status(HttpStatus.OK.value())
			.message(AuthStatus.OTP_VERIFIED_SUCCESS.getMessage())
			.build();
		
		return ResponseEntity.status(HttpStatus.OK).body(successResponse);
	}
	
	@GetMapping("/public/auth/csrf-token")
	public ResponseEntity<SuccessResponse<Void>> triggerCsrfToken() {
		SuccessResponse<Void> successResponse = SuccessResponse.<Void>builder()
			.status(HttpStatus.OK.value())
			.build();
		
		return ResponseEntity.status(HttpStatus.OK).body(successResponse);
	}
	
	@PostMapping("/auth/signout")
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

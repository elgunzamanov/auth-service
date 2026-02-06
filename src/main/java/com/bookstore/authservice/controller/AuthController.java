package com.bookstore.authservice.controller;

import com.bookstore.authservice.dto.common.ResponseDto;
import com.bookstore.authservice.service.auth.AuthService;
import com.bookstore.authservice.service.auth.CookieService;
import com.bookstore.authservice.service.auth.otp.OtpService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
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
	public ResponseEntity<ResponseDto<Map<String, String>>> signin(HttpServletResponse response, Authentication auth) {
		String email = auth.getName();
		authService.issuePreAuthToken(auth, response);
		String otpExpiration = otpService.sendOtpEmail(email);
		
		Map<String, String> data = Map.of("otpExpiration", otpExpiration);
		
		return ResponseEntity.ok(
			ResponseDto.<Map<String, String>>builder()
				.status(HttpStatus.OK.value())
				.message("OTP has been sent to your email. Please verify to complete signin.")
				.data(data)
				.build()
		);
	}
	
	@PostMapping("/public/auth/2fa/otp")
	public ResponseEntity<ResponseDto<Void>> verifyOtp(HttpServletResponse response) {
		cookieService.clearPreAuthTokenCookie(response);
		
		return ResponseEntity.ok(
			ResponseDto.<Void>builder()
				.status(HttpStatus.OK.value())
				.message("OTP verified successfully. You are now signed in.")
				.build()
		);
	}
	
	@GetMapping("/public/auth/csrf-token")
	public ResponseEntity<Void> triggerCsrfToken() {
		return ResponseEntity.ok().build();
	}
	
	@PostMapping("/auth/signout")
	public ResponseEntity<ResponseDto<Void>> signout(HttpServletResponse response) {
		cookieService.clearAccessTokenCookie(response);
		cookieService.clearCsrfTokenCookie(response);
		
		return ResponseEntity.ok(
			ResponseDto.<Void>builder()
				.status(HttpStatus.OK.value())
				.message("You’ve signed out successfully.")
				.build()
		);
	}
}

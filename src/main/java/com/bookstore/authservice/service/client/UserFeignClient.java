package com.bookstore.authservice.service.client;

import com.bookstore.authservice.dto.auth.UserAuthInfo;
import com.bookstore.authservice.dto.auth.SignUpRequest;
import com.bookstore.authservice.dto.auth.SignUpResponse;
import com.bookstore.authservice.dto.auth.VerificationTokenRequest;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "user-service")
public interface UserFeignClient {
	@GetMapping(value = "/users")
	UserAuthInfo getUser(@RequestParam("email") String email);
	
	@PostMapping(value = "/users")
	SignUpResponse createUser(@Valid @RequestBody SignUpRequest signUpRequest);
	
	@PutMapping(value = "/users/verification-token")
	void updateVerificationToken(@RequestBody VerificationTokenRequest request);
	
	@GetMapping(value = "/users/verification-token")
	SignUpResponse getUserByVerificationToken(@RequestParam("verificationToken") String verificationToken);
	
	@PutMapping(value = "/users")
	void markUserAsVerified(@RequestParam("email") String email);
}

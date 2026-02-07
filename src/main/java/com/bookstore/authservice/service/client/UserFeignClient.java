package com.bookstore.authservice.service.client;

import com.bookstore.authservice.dto.auth.AuthUserDto;
import com.bookstore.authservice.dto.auth.RegisterRequestDto;
import com.bookstore.authservice.dto.auth.RegisterResponseDto;
import com.bookstore.authservice.dto.common.SuccessResponse;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "user-service")
public interface UserFeignClient {
	@GetMapping(value = "/api/v1/users", consumes = "application/json")
	ResponseEntity<SuccessResponse<AuthUserDto>> getUser(@RequestParam String email);
	
	@PostMapping(value = "/api/v1/users", consumes = "application/json")
	ResponseEntity<SuccessResponse<RegisterResponseDto>> createUser(@Valid @RequestBody RegisterRequestDto registerRequestDto);
}

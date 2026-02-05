package com.bookstore.authservice.service.client;

import com.bookstore.authservice.dto.AuthUserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "user-service")
public interface UserFeignClient {
	@GetMapping(value = "/api/v1/users", consumes = "application/json")
	ResponseEntity<AuthUserDto> getUser(@RequestParam String email);
}

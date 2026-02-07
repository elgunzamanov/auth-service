package com.bookstore.authservice.dto.auth;

import lombok.Data;

@Data
public class RegisterResponseDto {
	private String firstName;
	private String lastName;
	private String email;
}

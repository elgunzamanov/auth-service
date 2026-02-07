package com.bookstore.authservice.dto;

import lombok.Data;

@Data
public class RegisterResponseDto {
	private String firstName;
	private String lastName;
	private String email;
}

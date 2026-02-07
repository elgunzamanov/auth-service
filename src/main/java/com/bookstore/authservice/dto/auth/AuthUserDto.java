package com.bookstore.authservice.dto.auth;

import lombok.Data;

import java.util.Set;

@Data
public class AuthUserDto {
	private String email;
	private String passwordHash;
	private Boolean isVerified;
	private Boolean isEnabled;
	private Set<RoleDto> roles;
}

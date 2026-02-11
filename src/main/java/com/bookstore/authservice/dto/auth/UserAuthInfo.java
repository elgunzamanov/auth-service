package com.bookstore.authservice.dto.auth;

import lombok.Data;

import java.util.Set;

@Data
public class UserAuthInfo {
	private String email;
	private String passwordHash;
	private Boolean isVerified;
	private Boolean isEnabled;
	private Set<RoleDto> roles;
}

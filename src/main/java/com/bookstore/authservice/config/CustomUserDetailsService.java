package com.bookstore.authservice.config;

import com.bookstore.authservice.dto.auth.AuthUserDto;
import com.bookstore.authservice.constant.ErrorMessage;
import com.bookstore.authservice.service.client.UserFeignClient;
import feign.FeignException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
	private final UserFeignClient userFeignClient;
	
	@Override
	@NonNull
	public UserDetails loadUserByUsername(@NonNull String username) throws AuthenticationException {
		AuthUserDto authUserDto;
		try {
			authUserDto = Objects.requireNonNull(userFeignClient.getUser(username).getBody()).getData();
		} catch (FeignException.NotFound | NullPointerException ex) {
			throw new BadCredentialsException(ErrorMessage.INVALID_CREDENTIALS.getMessage());
		}
		
		if (authUserDto == null) {
			throw new BadCredentialsException(ErrorMessage.INVALID_CREDENTIALS.getMessage());
		}
		
		if (!authUserDto.getIsVerified()) {
			throw new DisabledException(ErrorMessage.ACCOUNT_NOT_VERIFIED.getMessage());
		}
		
		if (!authUserDto.getIsEnabled()) {
			throw new DisabledException(ErrorMessage.ACCOUNT_DISABLED.getMessage());
		}
		
		var authorities = Optional.ofNullable(authUserDto.getRoles())
			.map(roles -> roles.stream()
				.filter(role -> role.getName() != null)
				.map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName().toUpperCase()))
				.toList())
			.orElse(java.util.Collections.emptyList());
		
		return new User(
			authUserDto.getEmail(),
			authUserDto.getPasswordHash(),
			authorities
		);
	}
}

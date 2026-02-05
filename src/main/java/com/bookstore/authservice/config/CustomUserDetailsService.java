package com.bookstore.authservice.config;

import com.bookstore.authservice.dto.AuthUserDto;
import com.bookstore.authservice.service.client.UserFeignClient;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
	private final UserFeignClient userFeignClient;
	
	@Override
	@NonNull
	public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
		AuthUserDto authUserDto;
		try {
			authUserDto = userFeignClient.getUser(username).getBody();
		} catch (feign.FeignException.NotFound ex) {
			throw new UsernameNotFoundException("User not found with username: " + username);
		}
		
		var authorities = Optional.ofNullable(Objects.requireNonNull(authUserDto).getRoles())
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

package com.bookstore.authservice.config;

import com.bookstore.authservice.constant.ApiEndpoint;
import com.bookstore.authservice.exception.JsonAccessDeniedHandler;
import com.bookstore.authservice.exception.JsonAuthenticationEntryPoint;
import com.bookstore.authservice.security.filter.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HttpBasicConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
	private final ObjectMapper objectMapper;
	
	public SecurityConfig(
		ObjectMapper objectMapper
	) {
		this.objectMapper = objectMapper;
	}
	
	@Bean
	SecurityFilterChain securityFilterChain(
		HttpSecurity httpSecurity,
		JsonUsernamePasswordAuthenticationFilter jsonUsernamePasswordAuthenticationFilter,
		PreAuthTokenValidatorFilter preAuthTokenValidatorFilter,
		OtpVerificationFilter otpVerificationFilter,
		AccessTokenGeneratorFilter accessTokenGeneratorFilter
	) {
		httpSecurity
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.cors(AbstractHttpConfigurer::disable)
			.csrf(AbstractHttpConfigurer::disable)

			.addFilterBefore(jsonUsernamePasswordAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
			.addFilterAfter(preAuthTokenValidatorFilter, UsernamePasswordAuthenticationFilter.class)
			.addFilterAfter(otpVerificationFilter, PreAuthTokenValidatorFilter.class)
			.addFilterAfter(accessTokenGeneratorFilter, OtpVerificationFilter.class)

			.authorizeHttpRequests(req -> {
				for (ApiEndpoint endpoint : ApiEndpoint.values()) {
					var matcher = req.requestMatchers(endpoint.getMethod(), endpoint.getPath());
					if (endpoint.getAllowedRoles() == null) {
						matcher.permitAll();
					} else if (endpoint.getAllowedRoles().isEmpty()) {
						matcher.authenticated();
					}
					else {
						matcher.hasAnyRole(endpoint.allowedRoleNames());
					}
				}
				
				req.anyRequest().authenticated();
			})
			
			.httpBasic(HttpBasicConfigurer::disable)
			.formLogin(AbstractHttpConfigurer::disable)
			.exceptionHandling(ex -> ex
				.authenticationEntryPoint(new JsonAuthenticationEntryPoint(objectMapper))
				.accessDeniedHandler(new JsonAccessDeniedHandler(objectMapper))
			);
		
		return httpSecurity.build();
	}
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}
	
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) {
		return configuration.getAuthenticationManager();
	}
}

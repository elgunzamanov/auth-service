package com.bookstore.authservice.config;

import com.bookstore.authservice.constant.ApiEndpoint;
import com.bookstore.authservice.exception.JsonAccessDeniedHandler;
import com.bookstore.authservice.exception.JsonAuthenticationEntryPoint;
import com.bookstore.authservice.security.filter.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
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
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;

@Configuration
public class SecurityConfig {
	private final String websiteBaseUrl;
	private final SecurityProperties secProps;
	private final ObjectMapper objectMapper;
	
	public SecurityConfig(
		@Value("${base-url.website}") String websiteBaseUrl,
		SecurityProperties secProps,
		ObjectMapper objectMapper
	) {
		this.websiteBaseUrl = websiteBaseUrl;
		this.secProps = secProps;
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
			.cors(cors -> cors.configurationSource(request -> buildCorsConfig()))
			.csrf(csrf -> csrf
				.csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
				.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
				.ignoringRequestMatchers(new CsrfIgnoreMatcher())
			)

			.addFilterAfter(new CsrfCookieFilter(secProps), CsrfFilter.class)
			.addFilterBefore(jsonUsernamePasswordAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
			.addFilterAfter(preAuthTokenValidatorFilter, UsernamePasswordAuthenticationFilter.class)
			.addFilterAfter(otpVerificationFilter, PreAuthTokenValidatorFilter.class)
			.addFilterAfter(accessTokenGeneratorFilter, OtpVerificationFilter.class)

			.authorizeHttpRequests(req -> {
				for (ApiEndpoint endpoint : ApiEndpoint.values()) {
					var matcher = req.requestMatchers(endpoint.getMethod(), endpoint.getPath());
					if (endpoint.getAllowedRoles() == null) {
						matcher.permitAll();
					} else {
						matcher.hasAnyRole(endpoint.getAllowedRoles().toArray(new String[0]));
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
	
	private CorsConfiguration buildCorsConfig() {
		CorsConfiguration config = new CorsConfiguration();
		config.setAllowedOrigins(List.of(websiteBaseUrl));
		config.setAllowedMethods(List.of(
			HttpMethod.GET.name(),
			HttpMethod.HEAD.name(),
			HttpMethod.POST.name(),
			HttpMethod.PUT.name(),
			HttpMethod.DELETE.name(),
			HttpMethod.OPTIONS.name()
		));
		config.setAllowedHeaders(List.of(
			HttpHeaders.AUTHORIZATION,
			HttpHeaders.CONTENT_TYPE,
			secProps.getCsrf().getHeaderName()
		));
		config.setExposedHeaders(List.of(HttpHeaders.AUTHORIZATION));
		config.setAllowCredentials(true);
		config.setMaxAge(3600L);
		return config;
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

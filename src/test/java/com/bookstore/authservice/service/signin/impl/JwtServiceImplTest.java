package com.bookstore.authservice.service.signin.impl;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class JwtServiceImplTest {
	private JwtServiceImpl jwtService;
	
	private final String secret = "myVerySecretKeyForJwtSigning123456789012345";
	
	@BeforeEach
	void setUp() {
		jwtService = new JwtServiceImpl(secret);
	}
	
	@Test
	void generateAccessToken_shouldCreateValidTokenWithAuthorities() {
		Authentication auth = Mockito.mock(Authentication.class);
		when(auth.getName()).thenReturn("test@user.com");
		String authorities = "ROLE_USER,ROLE_ADMIN";
		long expiration = 1000 * 60 * 60; // 1 saat
		
		String token = jwtService.generateAccessToken(auth, expiration, authorities);
		
		assertNotNull(token);
		Claims claims = jwtService.parseJwtClaims(token);
		assertEquals("test@user.com", claims.get("email"));
		assertEquals(authorities, claims.get("authorities"));
		assertEquals("Book Store", claims.getIssuer());
	}
	
	@Test
	void generatePreAuthToken_shouldCreateTokenWithOtpFalse() {
		Authentication auth = Mockito.mock(Authentication.class);
		when(auth.getName()).thenReturn("otp@user.com");
		
		String token = jwtService.generatePreAuthToken(auth, 60000, true);
		
		assertFalse(jwtService.parseOtpVerified(token));
		assertTrue(jwtService.parseKeepMeSignedIn(token));
		assertEquals("otp@user.com", jwtService.parseUsername(token));
	}
	
	@Test
	void isTokenValid_shouldReturnTrue_forValidToken() {
		Authentication auth = Mockito.mock(Authentication.class);
		when(auth.getName()).thenReturn("valid@user.com");
		String token = jwtService.generateAccessToken(auth, 10000, "ROLE_USER");
		
		assertTrue(jwtService.isTokenValid(token));
	}
	
	@Test
	void isTokenValid_shouldReturnFalse_forExpiredToken() throws InterruptedException {
		Authentication auth = Mockito.mock(Authentication.class);
		when(auth.getName()).thenReturn("expired@user.com");
		
		String token = jwtService.generateAccessToken(auth, 1, "ROLE_USER");
		
		Thread.sleep(10);
		
		assertFalse(jwtService.isTokenValid(token));
	}
	
	@Test
	void isTokenValid_shouldReturnFalse_forInvalidToken() {
		assertFalse(jwtService.isTokenValid("this-is-not-a-valid-token"));
	}
	
	@Test
	void parseUsername_shouldReturnCorrectEmail() {
		Authentication auth = Mockito.mock(Authentication.class);
		when(auth.getName()).thenReturn("elgun@example.com");
		String token = jwtService.generateAccessToken(auth, 50000, "USER");
		
		String email = jwtService.parseUsername(token);
		
		assertEquals("elgun@example.com", email);
	}
}

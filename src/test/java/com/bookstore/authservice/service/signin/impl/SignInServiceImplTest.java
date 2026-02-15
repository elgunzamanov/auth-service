package com.bookstore.authservice.service.signin.impl;

import com.bookstore.authservice.config.SecurityProperties;
import com.bookstore.authservice.dto.auth.SignInResponse;
import com.bookstore.authservice.security.details.WebAuthDetails;
import com.bookstore.authservice.service.signin.CookieService;
import com.bookstore.authservice.service.signin.JwtService;
import com.bookstore.authservice.service.signin.otp.OtpService;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SignInServiceImplTest {
	@Mock
	private OtpService otpService;
	
	@Mock
	private JwtService jwtService;
	
	@Mock(answer = org.mockito.Answers.RETURNS_DEEP_STUBS)
	private SecurityProperties secProps;
	
	@Mock
	private CookieService cookieService;
	
	@Mock
	private Authentication authentication;
	
	@Mock
	private HttpServletResponse response;
	
	@InjectMocks
	private SignInServiceImpl signInService;
	
	private static final String TEST_EMAIL = "user@bookstore.com";
	private static final String PRE_AUTH_COOKIE_NAME = "pre_auth_token";
	private static final String MOCK_JWT = "eyJhbGciOiJIUzI1NiJ9.mockToken";
	
	@BeforeEach
	void setUp() {
		when(secProps.getJwt().getPreAuthToken().getCookieName()).thenReturn(PRE_AUTH_COOKIE_NAME);
	}
	
	@Test
	@DisplayName("signIn metodu uğurla icra olunmalı, token verməli və OTP göndərməlidir")
	void signIn_shouldSucceed() {
		long mockOtpTtl = 60L;
		when(authentication.getName()).thenReturn(TEST_EMAIL);
		when(otpService.sendOtpEmail(TEST_EMAIL)).thenReturn(mockOtpTtl);
		
		when(jwtService.generatePreAuthToken(any(), anyLong(), anyBoolean())).thenReturn(MOCK_JWT);
		
		SignInResponse result = signInService.signIn(authentication, response);
		
		assertNotNull(result);
		assertEquals(mockOtpTtl, result.ttlSeconds());
		
		verify(cookieService, times(1)).addJwtCookie(response, PRE_AUTH_COOKIE_NAME, MOCK_JWT);
		verify(otpService, times(1)).sendOtpEmail(TEST_EMAIL);
	}
	
	@Test
	@DisplayName("issuePreAuthToken: WebAuthDetails true olduqda keepMeSignedIn true ötürülməlidir")
	void issuePreAuthToken_withKeepMeSignedInTrue() {
		WebAuthDetails details = new WebAuthDetails(true);
		when(authentication.getDetails()).thenReturn(details);
		when(jwtService.generatePreAuthToken(eq(authentication), anyLong(), eq(true))).thenReturn(MOCK_JWT);
		
		signInService.issuePreAuthToken(authentication, response);
		
		verify(jwtService).generatePreAuthToken(eq(authentication), anyLong(), eq(true));
		verify(cookieService).addJwtCookie(response, PRE_AUTH_COOKIE_NAME, MOCK_JWT);
	}
	
	@Test
	@DisplayName("issuePreAuthToken: WebAuthDetails false olduqda keepMeSignedIn false ötürülməlidir")
	void issuePreAuthToken_withKeepMeSignedInFalse() {
		WebAuthDetails details = new WebAuthDetails(false);
		when(authentication.getDetails()).thenReturn(details);
		when(jwtService.generatePreAuthToken(eq(authentication), anyLong(), eq(false))).thenReturn(MOCK_JWT);
		
		signInService.issuePreAuthToken(authentication, response);
		
		verify(jwtService).generatePreAuthToken(eq(authentication), anyLong(), eq(false));
	}
	
	@Test
	@DisplayName("issuePreAuthToken: Details WebAuthDetails tipində deyilsə, keepMeSignedIn false olmalıdır")
	void issuePreAuthToken_withOtherDetailsType() {
		when(authentication.getDetails()).thenReturn("not-web-auth-details");
		when(jwtService.generatePreAuthToken(any(), anyLong(), eq(false))).thenReturn(MOCK_JWT);
		
		signInService.issuePreAuthToken(authentication, response);
		
		verify(jwtService).generatePreAuthToken(any(), anyLong(), eq(false));
	}
}

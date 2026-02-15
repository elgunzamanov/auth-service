package com.bookstore.authservice.service.signin.otp.impl;

import com.bookstore.authservice.security.details.OtpData;
import com.bookstore.authservice.service.common.impl.EmailService;
import com.bookstore.authservice.service.signin.otp.OtpStorageService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OtpServiceImplTest {
	@Mock
	private OtpStorageService otpStorageService;
	
	@Mock
	private EmailService emailService;
	
	@InjectMocks
	private OtpServiceImpl otpService;
	
	private final String TEST_EMAIL = "user@example.com";
	private final String TEST_OTP = "123456";
	
	@Test
	@DisplayName("Yeni OTP yaradılmalı, yadda saxlanılmalı və email göndərilməlidir")
	void sendOtpEmail_shouldSucceed() {
		when(otpStorageService.exists(TEST_EMAIL)).thenReturn(false);
		when(emailService.loadOtpVerificationTemplate(anyString(), anyString(), anyString()))
			.thenReturn("Email Body");
		
		long ttl = otpService.sendOtpEmail(TEST_EMAIL);
		
		assertEquals(60, ttl);
		verify(otpStorageService).storeOtp(eq(TEST_EMAIL), anyString(), eq(60L));
		verify(emailService).send(eq(TEST_EMAIL), anyString(), eq("Email Body"));
	}
	
	@Test
	@DisplayName("Düzgün OTP daxil edildikdə true qaytarmalı və OTP-ni silməlidir")
	void verifyOtp_shouldReturnTrue_onValidOtp() {
		String hashed = com.bookstore.authservice.security.util.OtpUtil.hashOtp(TEST_OTP);
		OtpData mockEntry = new OtpData(hashed, 0);
		
		when(otpStorageService.getOtpEntry(TEST_EMAIL)).thenReturn(mockEntry);
		
		boolean result = otpService.verifyOtp(TEST_EMAIL, TEST_OTP);
		
		assertTrue(result);
		verify(otpStorageService).removeOtp(TEST_EMAIL);
	}
	
	@Test
	@DisplayName("Yanlış OTP daxil edildikdə cəhdləri artırmalıdır")
	void verifyOtp_shouldIncrementAttempts_onInvalidOtp() {
		String wrongHashed = "{bcrypt}wrong-password";
		OtpData mockEntry = new OtpData(wrongHashed, 0);
		
		when(otpStorageService.getOtpEntry(TEST_EMAIL)).thenReturn(mockEntry);
		when(otpStorageService.incrementAttempts(TEST_EMAIL)).thenReturn(1);
		
		boolean result = otpService.verifyOtp(TEST_EMAIL, TEST_OTP);
		
		assertFalse(result);
		verify(otpStorageService).incrementAttempts(TEST_EMAIL);
	}
	
	@Test
	@DisplayName("Maksimum cəhd sayına çatdıqda OTP-ni silməlidir")
	void verifyOtp_shouldRemoveOtp_whenMaxAttemptsReached() {
		String wrongHashed = "{bcrypt}invalid-otp";
		OtpData mockEntry = new OtpData(wrongHashed, 2);
		
		when(otpStorageService.getOtpEntry(TEST_EMAIL)).thenReturn(mockEntry);
		when(otpStorageService.incrementAttempts(TEST_EMAIL)).thenReturn(3);
		
		boolean result = otpService.verifyOtp(TEST_EMAIL, TEST_OTP);
		
		assertFalse(result);
		verify(otpStorageService).removeOtp(TEST_EMAIL);
	}
}

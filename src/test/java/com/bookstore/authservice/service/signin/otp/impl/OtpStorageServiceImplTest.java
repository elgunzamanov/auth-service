package com.bookstore.authservice.service.signin.otp.impl;

import com.bookstore.authservice.security.details.OtpData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OtpStorageServiceImplTest {
	@Mock
	private StringRedisTemplate redisTemplate;
	
	@Mock
	private ValueOperations<String, String> valueOperations;
	
	@InjectMocks
	private OtpStorageServiceImpl otpStorageService;
	
	private final String EMAIL = "test@bookstore.com";
	private final String HASHED_OTP = "{bcrypt}somehashedotp";
	private final String OTP_KEY = "auth:otp:" + EMAIL;
	private final String ATTEMPT_KEY = "auth:otp:attempts:" + EMAIL;
	
	@Test
	@DisplayName("OTP-ni yadda saxlamalı və köhnə cəhd sayını silməlidir")
	void storeOtp_shouldSaveToRedisAndClearAttempts() {
		when(redisTemplate.opsForValue()).thenReturn(valueOperations);
		
		otpStorageService.storeOtp(EMAIL, HASHED_OTP, 60L);
		
		verify(valueOperations).set(eq(OTP_KEY), eq(HASHED_OTP), eq(60L), eq(TimeUnit.SECONDS));
		verify(redisTemplate).delete(ATTEMPT_KEY);
	}
	
	@Test
	@DisplayName("Redis-də OTP varsa OtpData obyekti qaytarmalıdır")
	void getOtpEntry_shouldReturnOtpData_whenFound() {
		when(redisTemplate.opsForValue()).thenReturn(valueOperations);
		when(valueOperations.get(OTP_KEY)).thenReturn(HASHED_OTP);
		
		OtpData result = otpStorageService.getOtpEntry(EMAIL);
		
		assertNotNull(result);
		assertEquals(HASHED_OTP, result.hashedOtp());
	}
	
	@Test
	@DisplayName("Redis-də OTP yoxdursa null qaytarmalıdır")
	void getOtpEntry_shouldReturnNull_whenNotFound() {
		when(redisTemplate.opsForValue()).thenReturn(valueOperations);
		when(valueOperations.get(OTP_KEY)).thenReturn(null);
		
		assertNull(otpStorageService.getOtpEntry(EMAIL));
	}
	
	@Test
	@DisplayName("Cəhd sayını artırmalı və OTP-nin TTL-i ilə sinxron etməlidir")
	void incrementAttempts_shouldIncrementAndSyncTtl() {
		long mockTtl = 45L;
		when(redisTemplate.opsForValue()).thenReturn(valueOperations);
		when(valueOperations.increment(ATTEMPT_KEY)).thenReturn(1L);
		when(redisTemplate.getExpire(OTP_KEY, TimeUnit.SECONDS)).thenReturn(mockTtl);
		
		int attempts = otpStorageService.incrementAttempts(EMAIL);
		
		assertEquals(1, attempts);
		verify(valueOperations).increment(ATTEMPT_KEY);
		verify(redisTemplate).expire(ATTEMPT_KEY, mockTtl, TimeUnit.SECONDS);
	}
	
	@Test
	@DisplayName("Həm OTP həm də cəhd açarlarını (keys) silməlidir")
	void removeOtp_shouldDeleteBothKeys() {
		otpStorageService.removeOtp(EMAIL);
		verify(redisTemplate).delete(OTP_KEY);
		verify(redisTemplate).delete(ATTEMPT_KEY);
	}
	
	@Test
	@DisplayName("Açar mövcud olduqda true qaytarmalıdır")
	void exists_shouldReturnTrue_whenKeyExists() {
		when(redisTemplate.hasKey(OTP_KEY)).thenReturn(true);
		assertTrue(otpStorageService.exists(EMAIL));
	}
}

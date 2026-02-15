package com.bookstore.authservice.service.signin.otp.impl;

import com.bookstore.authservice.security.details.OtpData;
import com.bookstore.authservice.service.signin.otp.OtpStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class OtpStorageServiceImpl implements OtpStorageService {
	private static final String OTP_PREFIX = "auth:otp:";
	private static final String ATTEMPT_PREFIX = "auth:otp:attempts:";
	
	private final StringRedisTemplate redisTemplate;
	
	@Override
	public String storeOtp(String email, String hashedOtp, long ttlSeconds) {
		String otpKey = OTP_PREFIX + email;
		String attemptKey = ATTEMPT_PREFIX + email;
		
		Instant expiresAt = Instant.now().plusSeconds(ttlSeconds);
		
		redisTemplate.opsForValue()
			.set(otpKey, hashedOtp, ttlSeconds, TimeUnit.SECONDS);
		
		redisTemplate.opsForValue()
			.set(attemptKey, "0", ttlSeconds, TimeUnit.SECONDS);
		
		DateTimeFormatter formatter = DateTimeFormatter
			.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
			.withZone(ZoneId.systemDefault());
		
		return formatter.format(expiresAt);
	}
	
	@Override
	public OtpData getOtpEntry(String email) {
		String otpKey = OTP_PREFIX + email;
		
		String hashedOtp = redisTemplate.opsForValue().get(otpKey);
		if (hashedOtp == null) {
			return null;
		}
		
		Long ttl = redisTemplate.getExpire(otpKey, TimeUnit.MILLISECONDS);
		long expiresAt = Instant.now().toEpochMilli() + (ttl != null ? ttl : 0);
		
		return new OtpData(hashedOtp, expiresAt);
	}
	
	@Override
	public void removeOtp(String email) {
		redisTemplate.delete(OTP_PREFIX + email);
		redisTemplate.delete(ATTEMPT_PREFIX + email);
	}
	
	@Override
	public boolean exists(String email) {
		Boolean exists = redisTemplate.hasKey(OTP_PREFIX + email);
		return Boolean.TRUE.equals(exists);
	}
	
	@Override
	public int incrementAttempts(String email) {
		String attemptKey = ATTEMPT_PREFIX + email;
		Long attempts = redisTemplate.opsForValue().increment(attemptKey);
		
		return attempts != null ? attempts.intValue() : 0;
	}
}

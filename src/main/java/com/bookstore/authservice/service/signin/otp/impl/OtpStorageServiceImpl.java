package com.bookstore.authservice.service.signin.otp.impl;

import com.bookstore.authservice.security.details.OtpData;
import com.bookstore.authservice.service.signin.otp.OtpStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class OtpStorageServiceImpl implements OtpStorageService {
	private static final String OTP_PREFIX = "auth:otp:";
	private static final String ATTEMPT_PREFIX = "auth:otp:attempts:";
	
	private final StringRedisTemplate redisTemplate;
	
	@Override
	public void storeOtp(String email, String hashedOtp, long ttlSeconds) {
		String otpKey = OTP_PREFIX + email;
		String attemptKey = ATTEMPT_PREFIX + email;
		redisTemplate.opsForValue().set(otpKey, hashedOtp, ttlSeconds, TimeUnit.SECONDS);
		
		redisTemplate.delete(attemptKey);
	}
	
	@Override
	public OtpData getOtpEntry(String email) {
		String otpKey = OTP_PREFIX + email;
		String hashedOtp = redisTemplate.opsForValue().get(otpKey);
		
		if (hashedOtp == null) {
			return null;
		}
		
		return new OtpData(hashedOtp, 0);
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
		
		Long ttl = redisTemplate.getExpire(OTP_PREFIX + email, TimeUnit.SECONDS);
		if (ttl != null && ttl > 0) {
			redisTemplate.expire(attemptKey, ttl, TimeUnit.SECONDS);
		}
		
		return attempts != null ? attempts.intValue() : 0;
	}
}

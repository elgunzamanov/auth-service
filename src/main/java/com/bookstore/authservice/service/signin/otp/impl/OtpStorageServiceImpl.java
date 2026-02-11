package com.bookstore.authservice.service.signin.otp.impl;

import com.bookstore.authservice.security.details.OtpData;
import com.bookstore.authservice.service.signin.otp.OtpStorageService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpStorageServiceImpl implements OtpStorageService {
	private final ConcurrentHashMap<String, OtpEntry> otpMap = new ConcurrentHashMap<>();
	
	private static class OtpEntry {
		String hashedOtp;
		Instant expiresAt;
		
		OtpEntry(String hashedOtp, Instant expiresAt) {
			this.hashedOtp = hashedOtp;
			this.expiresAt = expiresAt;
		}
	}
	
	@Override
	public String storeOtp(String email, String hashedOtp, long ttlSeconds) {
		Instant expiresAt = Instant.now().plusSeconds(ttlSeconds);
		otpMap.put(email, new OtpEntry(hashedOtp, expiresAt));
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
			.withZone(ZoneId.systemDefault());
		return formatter.format(expiresAt);
	}
	
	@Override
	public OtpData getOtpEntry(String email) {
		OtpEntry entry = otpMap.get(email);
		if (entry == null || Instant.now().isAfter(entry.expiresAt)) {
			otpMap.remove(email);
			return null;
		}
		return new OtpData(entry.hashedOtp, entry.expiresAt.toEpochMilli());
	}
	
	@Override
	public void removeOtp(String email) {
		otpMap.remove(email);
	}
}

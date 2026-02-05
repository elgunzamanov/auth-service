package com.bookstore.authservice.service.auth.otp;

import com.bookstore.authservice.security.details.OtpData;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpStorageService {
	private final ConcurrentHashMap<String, OtpEntry> otpMap = new ConcurrentHashMap<>();
	
	private static class OtpEntry {
		String hashedOtp;
		Instant expiresAt;
		
		OtpEntry(String hashedOtp, Instant expiresAt) {
			this.hashedOtp = hashedOtp;
			this.expiresAt = expiresAt;
		}
	}
	
	public String storeOtp(String email, String hashedOtp, long ttlSeconds) {
		Instant expiresAt = Instant.now().plusSeconds(ttlSeconds);
		otpMap.put(email, new OtpEntry(hashedOtp, expiresAt));
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
			.withZone(ZoneId.systemDefault());
		
		return formatter.format(expiresAt);
	}
	
	public OtpData getOtpEntry(String email) {
		OtpEntry entry = otpMap.get(email);
		if (Objects.isNull(entry) || Instant.now().isAfter(entry.expiresAt)) {
			otpMap.remove(email);
			return null;
		}
		return new OtpData(entry.hashedOtp, entry.expiresAt.toEpochMilli());
	}
	
	public void removeOtp(String email) {
		otpMap.remove(email);
	}
}

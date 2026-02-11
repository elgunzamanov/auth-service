package com.bookstore.authservice.service.signin.otp;

import com.bookstore.authservice.security.details.OtpData;

public interface OtpStorageService {
	/**
	 * Stores a hashed OTP for the given email with a TTL (time-to-live).
	 *
	 * @param email the email address associated with the OTP
	 * @param hashedOtp the hashed OTP
	 * @param ttlSeconds time-to-live in seconds
	 * @return the expiration time formatted as "yyyy-MM-dd HH:mm:ss"
	 */
	String storeOtp(String email, String hashedOtp, long ttlSeconds);
	
	/**
	 * Retrieves the OTP data for the given email if it exists and is not expired.
	 *
	 * @param email the email address
	 * @return OtpData object or null if not found or expired
	 */
	OtpData getOtpEntry(String email);
	
	/**
	 * Removes the OTP associated with the given email.
	 *
	 * @param email the email address
	 */
	void removeOtp(String email);
}

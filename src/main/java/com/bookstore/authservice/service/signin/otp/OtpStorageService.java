package com.bookstore.authservice.service.signin.otp;

import com.bookstore.authservice.security.details.OtpData;

/**
 * Storage abstraction for handling One-Time Password (OTP) lifecycle operations.
 *
 * <p>This service is responsible for:
 * <ul>
 *     <li>Storing hashed OTP values with expiration (TTL)</li>
 *     <li>Retrieving OTP data for verification</li>
 *     <li>Tracking failed verification attempts</li>
 *     <li>Removing OTP entries when expired or successfully verified</li>
 * </ul>
 *
 * <p>Implementations are expected to use a distributed and TTL-capable storage
 * system (e.g., Redis) in production environments to ensure scalability,
 * multi-instance support, and automatic expiration handling.
 */
public interface OtpStorageService {
	
	/**
	 * Stores a hashed OTP for the given email with a defined time-to-live (TTL).
	 *
	 * @param email      the unique identifier associated with the OTP (usually user email)
	 * @param hashedOtp  the securely hashed OTP value
	 * @param ttlSeconds the expiration time in seconds
	 * @return formatted expiration timestamp as a String
	 */
	String storeOtp(String email, String hashedOtp, long ttlSeconds);
	
	/**
	 * Retrieves the stored OTP entry for the given email.
	 *
	 * @param email the unique identifier associated with the OTP
	 * @return {@link OtpData} containing the hashed OTP and expiration timestamp,
	 *         or {@code null} if not found or expired
	 */
	OtpData getOtpEntry(String email);
	
	/**
	 * Removes the OTP entry and related metadata (e.g., attempt counters)
	 * for the given email.
	 *
	 * @param email the unique identifier associated with the OTP
	 */
	void removeOtp(String email);
	
	/**
	 * Checks whether an active (non-expired) OTP exists for the given email.
	 *
	 * @param email the unique identifier associated with the OTP
	 * @return {@code true} if an OTP entry exists and is still valid,
	 *         otherwise {@code false}
	 */
	boolean exists(String email);
	
	/**
	 * Increments the failed verification attempt counter for the given email.
	 *
	 * <p>This method is typically used to prevent brute-force attacks.
	 *
	 * @param email the unique identifier associated with the OTP
	 * @return the updated number of failed attempts
	 */
	int incrementAttempts(String email);
}

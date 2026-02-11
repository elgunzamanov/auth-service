package com.bookstore.authservice.service.signin.otp;

public interface OtpService {
	/**
	 * Generates an OTP, stores it, and sends it via email.
	 *
	 * @param email the email address to send the OTP to
	 * @return the OTP expiration time formatted as "yyyy-MM-dd'T'HH:mm:ss"
	 */
	String sendOtpEmail(String email);
	
	/**
	 * Verifies a submitted OTP against the stored hashed OTP.
	 *
	 * @param email the email address associated with the OTP
	 * @param submittedOtp the OTP provided by the user
	 * @return true if the OTP is valid, false otherwise
	 */
	boolean verifyOtp(String email, String submittedOtp);
}

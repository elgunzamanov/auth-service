package com.bookstore.authservice.service.common;

public interface NotificationService {
	/**
	 * Send a notification
	 * @param recipient target (email, phone, push token, etc.)
	 * @param subject optional subject
	 * @param body message content
	 */
	void send(String recipient, String subject, String body);
	
	/**
	 * Load user registration template and populate placeholders.
	 *
	 * @param templatePath Path to the template file
	 * @param token User-specific token to be inserted in the template
	 * @param firstName User's first name
	 * @param lastName User's last name
	 * @return Populated template content as String
	 */
	String loadUserRegistrationTemplate(
		String templatePath,
		String token,
		String firstName,
		String lastName
	);
	
	/**
	 * Load OTP verification template
	 * @param templatePath path to template
	 * @param otp one-time password
	 * @param otpExpiration OTP expiration in minutes
	 * @return populated template content
	 */
	String loadOtpVerificationTemplate(String templatePath, String otp, String otpExpiration);
}

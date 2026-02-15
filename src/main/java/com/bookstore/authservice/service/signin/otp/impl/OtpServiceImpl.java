package com.bookstore.authservice.service.signin.otp.impl;

import com.bookstore.authservice.security.details.OtpData;
import com.bookstore.authservice.security.util.OtpUtil;
import com.bookstore.authservice.service.common.impl.EmailService;
import com.bookstore.authservice.service.signin.otp.OtpService;
import com.bookstore.authservice.service.signin.otp.OtpStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class OtpServiceImpl implements OtpService {
	private static final int EXPIRATION_OTP_SECONDS = 60;
	private static final int MAX_ATTEMPTS = 3;
	
	private final OtpStorageService otpStorageService;
	private final EmailService emailService;
	
	@Override
	public long sendOtpEmail(String email) {
		if (otpStorageService.exists(email)) {
			throw new IllegalStateException(
				"OTP already sent. Please wait before requesting again."
			);
		}
		
		String otp = OtpUtil.generateOtp();
		String hashedOtp = OtpUtil.hashOtp(otp);
		
		otpStorageService.storeOtp(email, hashedOtp, EXPIRATION_OTP_SECONDS);
		
		emailService.send(
			email,
			"Your OTP code to complete signin",
			emailService.loadOtpVerificationTemplate(
				"templates/otp-verification.html",
				otp,
				EXPIRATION_OTP_SECONDS + " seconds"
			)
		);
		
		return EXPIRATION_OTP_SECONDS;
	}
	
	@Override
	public boolean verifyOtp(String email, String submittedOtp) {
		OtpData entry = otpStorageService.getOtpEntry(email);
		
		if (entry == null) {
			return false;
		}
		
		boolean isValid = OtpUtil.verifyOtp(submittedOtp, entry.hashedOtp());
		
		if (isValid) {
			otpStorageService.removeOtp(email);
			return true;
		}
		
		int attempts = otpStorageService.incrementAttempts(email);
		
		if (attempts >= MAX_ATTEMPTS) {
			otpStorageService.removeOtp(email);
		}
		
		return false;
	}
}

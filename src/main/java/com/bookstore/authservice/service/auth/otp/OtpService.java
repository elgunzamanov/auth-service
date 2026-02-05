package com.bookstore.authservice.service.auth.otp;

import com.bookstore.authservice.security.details.OtpData;
import com.bookstore.authservice.security.util.OtpUtil;
import com.bookstore.authservice.service.common.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;

@RequiredArgsConstructor
@Service
public class OtpService {
	private static final long EXPIRATION_OTP_SECONDS = 60;
	private final OtpStorageService otpStorageService;
	private final EmailService emailService;
	
	public String sendOtpEmail(String email) {
		String otp = OtpUtil.generateOtp();
		String hashedOtp = OtpUtil.hashOtp(otp);
		String otpExpiration = otpStorageService.storeOtp(email, hashedOtp, EXPIRATION_OTP_SECONDS);
		
		emailService.sendEmail(
			email,
			"Your OTP code to complete signin",
			emailService.loadOtpVerificationTemplate(
				"templates/otp-verification.html",
				otp,
				EXPIRATION_OTP_SECONDS + " seconds"
			)
		);
		
		return otpExpiration;
	}
	
	public boolean verifyOtp(String email, String submittedOtp) {
		OtpData entry = otpStorageService.getOtpEntry(email);
		if (Objects.isNull(entry)) return false;
		
		boolean isValid = OtpUtil.verifyOtp(submittedOtp, entry.hashedOtp());
		if (isValid) otpStorageService.removeOtp(email);
		return isValid;
	}
}

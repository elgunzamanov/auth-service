package com.bookstore.authservice.security.util;

import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Random;

public class OtpUtil {
	private static final PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
	
	public static String generateOtp() {
		Random random = new Random();
		int otp = 100000 + random.nextInt(900000);
		return String.valueOf(otp);
	}
	
	public static String hashOtp(String otp) {
		return encoder.encode(otp);
	}
	
	public static boolean verifyOtp(String rawOtp, String hashedOtp) {
		return encoder.matches(rawOtp, hashedOtp);
	}
}

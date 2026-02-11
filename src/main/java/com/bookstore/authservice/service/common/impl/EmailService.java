package com.bookstore.authservice.service.common.impl;

import com.bookstore.authservice.service.common.NotificationService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@Service
public class EmailService implements NotificationService {
	private final JavaMailSender javaMailSender;
	
	@Value("${base-url.website}")
	private String websiteBaseUrl;
	
	@Value("${spring.mail.username}")
	private String mailUsername;
	
	public EmailService(JavaMailSender javaMailSender) {
		this.javaMailSender = javaMailSender;
	}
	
	@Override
	@Async
	public void send(String recipient, String subject, String body) {
		try {
			MimeMessage mimeMessage = javaMailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");
			helper.setFrom(mailUsername);
			helper.setTo(recipient);
			helper.setSubject(subject);
			helper.setText(body, true);
			javaMailSender.send(mimeMessage);
		} catch (MessagingException e) {
			throw new RuntimeException("Failed to send email!", e);
		}
	}
	
	private String loadTemplate(String templatePath, Map<String, String> replacements) {
		try (var inputStream = new ClassPathResource(templatePath).getInputStream()) {
			String template = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
			for (Map.Entry<String, String> entry : replacements.entrySet()) {
				template = template.replace(entry.getKey(), entry.getValue());
			}
			return template;
		} catch (Exception e) {
			return "";
		}
	}
	
	@Override
	public String loadUserRegistrationTemplate(
		String templatePath,
		String token,
		String firstName,
		String lastName
	) {
		return loadTemplate(
			templatePath,
			Map.of(
				"${websiteBaseUrl}", websiteBaseUrl,
				"${token}", token,
				"${firstName}", firstName,
				"${lastName}", lastName
			)
		);
	}
	
	@Override
	public String loadOtpVerificationTemplate(String templatePath, String otp, String otpExpiration) {
		return loadTemplate(templatePath, Map.of(
			"${otp}", otp,
			"${otpExpiration}", otpExpiration,
			"${websiteBaseUrl}", websiteBaseUrl
		));
	}
}

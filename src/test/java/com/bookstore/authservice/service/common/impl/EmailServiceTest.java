package com.bookstore.authservice.service.common.impl;

import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {
	@Mock
	private JavaMailSender javaMailSender;
	
	@InjectMocks
	private EmailService emailService;
	
	@BeforeEach
	void setUp() {
		ReflectionTestUtils.setField(emailService, "websiteBaseUrl", "http://localhost:3000");
		ReflectionTestUtils.setField(emailService, "mailUsername", "noreply@bookstore.com");
	}
	
	@Test
	void send_shouldSendEmailSuccessfully() {
		String recipient = "test@example.com";
		String subject = "Test Subject";
		String body = "<p>Test Body</p>";
		
		Session session = Session.getInstance(new Properties());
		MimeMessage mimeMessage = new MimeMessage(session);
		
		when(javaMailSender.createMimeMessage()).thenReturn(mimeMessage);
		
		assertDoesNotThrow(() -> emailService.send(recipient, subject, body));
		verify(javaMailSender, times(1)).send(any(MimeMessage.class));
	}
	
	@Test
	void send_shouldThrowRuntimeException_whenMessagingExceptionOccurs() {
		MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
		when(javaMailSender.createMimeMessage()).thenReturn(mimeMessage);
		
		doThrow(new RuntimeException(new MessagingException("Connection failed")))
			.when(javaMailSender).send(any(MimeMessage.class));
		
		RuntimeException exception = assertThrows(RuntimeException.class,
			() -> emailService.send("user@test.com", "Subject", "Body"));
		
		assertNotNull(exception.getMessage());
	}
	
	@Test
	void loadUserRegistrationTemplate_shouldReturnString() {
		String result = emailService.loadUserRegistrationTemplate("templates/reg.html", "token123", "Ali", "Aliyev");
		assertNotNull(result);
	}
	
	@Test
	void loadOtpVerificationTemplate_shouldReturnString() {
		String result = emailService.loadOtpVerificationTemplate("templates/otp.html", "123456", "2 min");
		assertNotNull(result);
	}
}

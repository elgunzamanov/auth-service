package com.bookstore.authservice;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

@OpenAPIDefinition(
	info = @Info(
		title = "Auth microservice REST API Documentation",
		description = "Book Store Auth microservice REST API Documentation",
		version = "v1",
		contact = @Contact(
			name = "Elgun Zamanov",
			email = "elgunzamanv@gmail.com",
			url = "https://www.bookstore.com"
		)
	)
)
@EnableFeignClients
@EnableWebSecurity
@EnableAsync
@SpringBootApplication
public class AuthServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(AuthServiceApplication.class, args);
	}
}

package com.bookstore.authservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {
	private final Jwt jwt = new Jwt();
	private final Csrf csrf = new Csrf();
	
	@Getter
	@Setter
	public static class Jwt {
		private String secret;
		private Token accessToken = new Token();
		private Token preAuthToken = new Token();
		
		@Getter
		@Setter
		public static class Token {
			private String cookieName;
			private String path;
			private boolean secure;
			private boolean httpOnly;
			private String sameSite;
			private String domain;
		}
	}
	
	@Getter
	@Setter
	public static class Csrf {
		private String cookieName;
		private String headerName;
		private String path;
		private boolean secure;
		private boolean httpOnly;
		private String sameSite;
	}
}

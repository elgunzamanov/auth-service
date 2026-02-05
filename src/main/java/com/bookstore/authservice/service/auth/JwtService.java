package com.bookstore.authservice.service.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

@Service
public class JwtService {
	private final SecretKey secretKey;
	
	public JwtService(@Value("${security.jwt.secret}") String secret) {
		this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}
	
	public String generateAccessToken(Authentication authentication, long expiration, String authorities) {
		return generateToken(authentication, expiration,
			Map.of("authorities", authorities)
		);
	}
	
	public String generatePreAuthToken(Authentication authentication, long expiration, boolean keepMeSignedIn) {
		return generateToken(authentication, expiration,
			Map.of(
				"otpVerified", false,
				"keepMeSignedIn", keepMeSignedIn
			)
		);
	}
	
	private String generateToken(
		Authentication authentication,
		long expiration,
		Map<String, Object> extraClaims
	) {
		JwtBuilder builder = Jwts.builder()
			.issuer("Book Store")
			.subject("bookstore.com")
			.claim("username", authentication.getName())
			.issuedAt(new Date())
			.expiration(new Date(System.currentTimeMillis() + expiration));
		
		if (Objects.nonNull(extraClaims) && !extraClaims.isEmpty()) {
			extraClaims.forEach(builder::claim);
		}
		
		return builder.signWith(secretKey).compact();
	}
	
	public boolean isTokenValid(String token) {
		try {
			Claims claims = parseJwtClaims(token);
			Date expiration = claims.getExpiration();
			return Objects.nonNull(expiration) && expiration.after(new Date());
		} catch (Exception e) {
			return false;
		}
	}
	
	public Claims parseJwtClaims(String jwt) {
		return Jwts.parser()
			.verifyWith(secretKey)
			.build()
			.parseSignedClaims(jwt)
			.getPayload();
	}
	
	public <T> T parseJwtClaim(String jwt, Function<Claims, T> claimsResolver) {
		Claims claims = parseJwtClaims(jwt);
		return claimsResolver.apply(claims);
	}
	
	public String parseUsername(String jwt) {
		return parseJwtClaim(jwt, claims -> claims.get("username", String.class));
	}
	
	public boolean parseOtpVerified(String jwt) {
		return parseJwtClaim(jwt, claims -> claims.get("otpVerified", Boolean.class));
	}
	
	public boolean parseKeepMeSignedIn(String jwt) {
		return parseJwtClaim(jwt, claims -> claims.get("keepMeSignedIn", Boolean.class));
	}
}

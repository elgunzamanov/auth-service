package com.bookstore.authservice.service.signin;

import io.jsonwebtoken.Claims;
import org.springframework.security.core.Authentication;

import java.util.function.Function;

/**
 * Service interface for handling JWT (JSON Web Token) operations such as
 * generating tokens, validating tokens, and extracting claims.
 */
public interface JwtService {
	
	/**
	 * Generates an access token for the given {@link Authentication}.
	 *
	 * @param authentication the authentication object containing user details
	 * @param expiration     the token expiration time in milliseconds
	 * @param authorities    the authorities/roles to include in the token
	 * @return a signed JWT as a {@link String}
	 */
	String generateAccessToken(Authentication authentication, long expiration, String authorities);
	
	/**
	 * Generates a pre-authentication token for scenarios like login before OTP verification.
	 *
	 * @param authentication   the authentication object containing user details
	 * @param expiration       the token expiration time in milliseconds
	 * @param keepMeSignedIn   whether the user selected "keep me signed in"
	 * @return a signed JWT as a {@link String}
	 */
	String generatePreAuthToken(Authentication authentication, long expiration, boolean keepMeSignedIn);
	
	/**
	 * Validates whether the provided JWT is correctly signed and not expired.
	 *
	 * @param token the JWT string to validate
	 * @return {@code true} if the token is valid, {@code false} otherwise
	 */
	boolean isTokenValid(String token);
	
	/**
	 * Parses all claims from the given JWT.
	 *
	 * @param jwt the JWT string
	 * @return the {@link Claims} object containing all token claims
	 */
	Claims parseJwtClaims(String jwt);
	
	/**
	 * Extracts a specific claim from the JWT using a resolver function.
	 *
	 * @param jwt             the JWT string
	 * @param claimsResolver  a function that extracts the desired claim from {@link Claims}
	 * @param <T>             the type of the extracted claim
	 * @return the extracted claim value
	 */
	<T> T parseJwtClaim(String jwt, Function<Claims, T> claimsResolver);
	
	/**
	 * Extracts the username stored in the JWT.
	 *
	 * @param jwt the JWT string
	 * @return the username as a {@link String}
	 */
	String parseUsername(String jwt);
	
	/**
	 * Extracts the OTP verification status from the JWT.
	 *
	 * @param jwt the JWT string
	 * @return {@code true} if OTP is verified, {@code false} otherwise
	 */
	boolean parseOtpVerified(String jwt);
	
	/**
	 * Extracts the "keep me signed in" status from the JWT.
	 *
	 * @param jwt the JWT string
	 * @return {@code true} if "keep me signed in" is enabled, {@code false} otherwise
	 */
	boolean parseKeepMeSignedIn(String jwt);
}

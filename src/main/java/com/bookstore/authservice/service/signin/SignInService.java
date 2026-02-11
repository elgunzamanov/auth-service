package com.bookstore.authservice.service.signin;

import com.bookstore.authservice.dto.auth.SignInResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;

/**
 * Service interface for handling user sign-in operations.
 * <p>
 * Responsibilities include issuing pre-authentication tokens,
 * sending OTPs to the user's email, and returning any data
 * required for the client response.
 * </p>
 */
public interface SignInService {
	/**
	 * Handles the sign-in process for a user.
	 * <p>
	 * This method performs the following actions:
	 * <ol>
	 *     <li>Extracts the user's email from the {@link Authentication} object.</li>
	 *     <li>Issues a pre-authentication token and attaches it to the {@link HttpServletResponse}.</li>
	 *     <li>Sends an OTP to the user's email and obtains its expiration time.</li>
	 *     <li>Returns a {@link SignInResponse} containing relevant response data, e.g., OTP expiration.</li>
	 * </ol>
	 * </p>
	 *
	 * @param auth     the {@link Authentication} object containing user credentials
	 * @param response the {@link HttpServletResponse} to which the pre-auth token can be added
	 * @return a {@link SignInResponse} containing response data such as the OTP expiration timestamp
	 */
	SignInResponse signIn(Authentication auth, HttpServletResponse response);
	
	/**
	 * Issues a pre-authentication token for the given {@link Authentication}
	 * and sets it as a cookie in the HTTP response.
	 *
	 * @param auth     the authentication object containing user details
	 * @param response the HTTP response where the JWT cookie will be added
	 */
	void issuePreAuthToken(Authentication auth, HttpServletResponse response);
}

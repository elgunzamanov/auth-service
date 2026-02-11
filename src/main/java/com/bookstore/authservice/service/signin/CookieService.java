package com.bookstore.authservice.service.signin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Service interface for managing JWT and CSRF cookies.
 * Provides methods for reading, adding, and clearing cookies.
 */
public interface CookieService {
	/**
	 * Retrieves the value of a cookie from the incoming HTTP request.
	 *
	 * @param request    the HTTP request
	 * @param cookieName the name of the cookie to retrieve
	 * @return the cookie value, or {@code null} if the cookie is not present
	 */
	String getTokenFromCookie(HttpServletRequest request, String cookieName);
	
	/**
	 * Adds a JWT cookie to the HTTP response.
	 *
	 * @param response   the HTTP response
	 * @param cookieName the name of the cookie
	 * @param jwt        the JWT value to set in the cookie
	 */
	void addJwtCookie(HttpServletResponse response, String cookieName, String jwt);
	
	/**
	 * Clears the pre-authentication token cookie.
	 *
	 * @param response the HTTP response
	 */
	void clearPreAuthTokenCookie(HttpServletResponse response);
	
	/**
	 * Clears the access token cookie.
	 *
	 * @param response the HTTP response
	 */
	void clearAccessTokenCookie(HttpServletResponse response);
	
	/**
	 * Clears the CSRF token cookie.
	 *
	 * @param response the HTTP response
	 */
	void clearCsrfTokenCookie(HttpServletResponse response);
}

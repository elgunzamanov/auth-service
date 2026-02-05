package com.bookstore.authservice.config;

import com.bookstore.authservice.constant.ApiEndpoint;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.util.Map;
import java.util.Set;

import static com.bookstore.authservice.constant.ApiEndpoint.XSRF_TOKEN;

@Slf4j
public class CsrfIgnoreMatcher implements RequestMatcher {
	private static final Set<String> SAFE_METHODS = Set.of(
		HttpMethod.GET.name(),
		HttpMethod.HEAD.name(),
		HttpMethod.OPTIONS.name()
	);
	
	private static final Map<HttpMethod, Set<String>> EXCLUDED_ENDPOINTS = Map.of(
		HttpMethod.POST, Set.of(
			ApiEndpoint.SIGNIN.getPath(),
			ApiEndpoint.TWO_FACTOR_OTP.getPath()
		)
	);
	
	private static final Set<String> CSRF_IGNORED_PATHS = Set.of(
		XSRF_TOKEN.getPath()
	);
	
	@Override
	public boolean matches(HttpServletRequest request) {
		String path = request.getRequestURI();
		HttpMethod method;
		
		try {
			method = HttpMethod.valueOf(request.getMethod());
		} catch (IllegalArgumentException | NullPointerException ex) {
			return false;
		}
		
		if (SAFE_METHODS.contains(method.name()) && CSRF_IGNORED_PATHS.contains(path)) {
			return true;
		}
		
		return EXCLUDED_ENDPOINTS.getOrDefault(method, Set.of()).contains(path);
	}
}

package com.bookstore.authservice.security.util;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

public class SanitizationUtil {
	public static String sanitize(String input) {
		return Jsoup.clean(input, Safelist.basic());
	}
}

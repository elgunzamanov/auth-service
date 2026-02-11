package com.bookstore.authservice.constant;

import lombok.Getter;

@Getter
public enum ApiPath {
	BASE("/auth");
	
	private final String value;
	
	ApiPath(String value) {
		this.value = value;
	}
	public String path(String suffix) {
		return value + suffix;
	}
	
	public String value() {
		return value;
	}
	
	@Override
	public String toString() {
		return value;
	}
}

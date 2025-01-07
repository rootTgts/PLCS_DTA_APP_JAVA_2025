package com.wissen.dta.exception;

public class CustomExceptions extends RuntimeException {
	private String message;

	public CustomExceptions(String message) {
		this.message = message;
	}
}

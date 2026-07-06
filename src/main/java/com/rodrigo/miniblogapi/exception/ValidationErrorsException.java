package com.rodrigo.miniblogapi.exception;

import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
public class ValidationErrorsException extends RuntimeException {

	private final Map<String, List<String>> errors;

	public ValidationErrorsException(Map<String, List<String>> errors) {
		super("The given data was invalid.");
		this.errors = errors;
	}

}

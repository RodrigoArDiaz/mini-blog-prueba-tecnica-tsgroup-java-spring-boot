package com.rodrigo.miniblogapi.exception;

import com.rodrigo.miniblogapi.support.ApiProblemResponse;
import com.rodrigo.miniblogapi.support.ProblemTypes;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final String VALIDATION_DETAIL = "The given data was invalid.";

	private static final String VALIDATION_TITLE = "Validation failed";

	private final ProblemTypes problemTypes;

	public GlobalExceptionHandler(ProblemTypes problemTypes) {
		this.problemTypes = problemTypes;
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException exception) {
		Map<String, List<String>> errors = new LinkedHashMap<>();

		for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
			String field = normalizeFieldName(fieldError.getField());
			errors.computeIfAbsent(field, ignored -> new ArrayList<>()).add(fieldError.getDefaultMessage());
		}

		return ApiProblemResponse.make(
				422,
				VALIDATION_DETAIL,
				Map.of("errors", errors),
				VALIDATION_TITLE,
				problemTypes.validation()
		);
	}

	@ExceptionHandler(ValidationErrorsException.class)
	public ResponseEntity<Map<String, Object>> handleValidationErrors(ValidationErrorsException exception) {
		return ApiProblemResponse.make(
				422,
				VALIDATION_DETAIL,
				Map.of("errors", exception.getErrors()),
				VALIDATION_TITLE,
				problemTypes.validation()
		);
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<Map<String, Object>> handleInvalidCredentials(InvalidCredentialsException exception) {
		return ApiProblemResponse.make(
				422,
				VALIDATION_DETAIL,
				Map.of("errors", Map.of("email", List.of("The provided credentials are incorrect."))),
				VALIDATION_TITLE,
				problemTypes.invalidCredentials()
		);
	}

	private String normalizeFieldName(String field) {
		if ("passwordConfirmation".equals(field)) {
			return "password_confirmation";
		}

		return field;
	}

}

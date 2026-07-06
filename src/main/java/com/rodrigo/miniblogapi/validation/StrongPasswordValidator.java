package com.rodrigo.miniblogapi.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

	private static final Pattern UPPER_LOWER = Pattern.compile("(\\p{Ll}+.*\\p{Lu})|(\\p{Lu}+.*\\p{Ll})");

	private static final Pattern NUMBER = Pattern.compile("\\pN");

	private static final Pattern SPECIAL = Pattern.compile("\\p{Z}|\\p{S}|\\p{P}");

	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		if (value == null) {
			return true;
		}

		if (value.length() < 8) {
			return false;
		}

		if (!UPPER_LOWER.matcher(value).find()) {
			return false;
		}

		if (!NUMBER.matcher(value).find()) {
			return false;
		}

		return SPECIAL.matcher(value).find();
	}

}

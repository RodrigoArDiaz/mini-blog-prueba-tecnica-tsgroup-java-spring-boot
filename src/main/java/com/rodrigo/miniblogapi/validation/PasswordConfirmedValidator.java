package com.rodrigo.miniblogapi.validation;

import com.rodrigo.miniblogapi.dto.request.RegisterRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordConfirmedValidator implements ConstraintValidator<PasswordConfirmed, RegisterRequest> {

	@Override
	public boolean isValid(RegisterRequest request, ConstraintValidatorContext context) {
		if (request == null || request.password() == null || request.passwordConfirmation() == null) {
			return true;
		}

		if (request.password().equals(request.passwordConfirmation())) {
			return true;
		}

		context.disableDefaultConstraintViolation();
		context.buildConstraintViolationWithTemplate("The password confirmation does not match.")
				.addPropertyNode("password")
				.addConstraintViolation();

		return false;
	}

}

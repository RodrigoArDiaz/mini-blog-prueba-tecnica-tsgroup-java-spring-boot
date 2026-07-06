package com.rodrigo.miniblogapi.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
		@NotBlank(message = "The email field is required.")
		@Email(message = "The email field must be a valid email address.")
		String email,

		@NotBlank(message = "The password field is required.")
		String password
) {
}

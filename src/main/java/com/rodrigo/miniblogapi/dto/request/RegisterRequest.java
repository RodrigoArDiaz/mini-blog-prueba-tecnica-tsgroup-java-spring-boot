package com.rodrigo.miniblogapi.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.rodrigo.miniblogapi.validation.PasswordConfirmed;
import com.rodrigo.miniblogapi.validation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@PasswordConfirmed
public record RegisterRequest(
		@NotBlank(message = "The name field is required.")
		@Size(max = 255, message = "The name field must not be greater than 255 characters.")
		String name,

		@NotBlank(message = "The email field is required.")
		@Email(message = "The email field must be a valid email address.")
		@Size(max = 255, message = "The email field must not be greater than 255 characters.")
		String email,

		@NotBlank(message = "The password field is required.")
		@StrongPassword
		String password,

		@NotBlank(message = "The password confirmation field is required.")
		@JsonProperty("password_confirmation")
		String passwordConfirmation
) {
}

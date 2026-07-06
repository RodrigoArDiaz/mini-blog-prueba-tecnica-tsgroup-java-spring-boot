package com.rodrigo.miniblogapi.dto.response;

public record AuthResponse(
		UserResponse user,
		String token
) {
}

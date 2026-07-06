package com.rodrigo.miniblogapi.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.rodrigo.miniblogapi.entity.User;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public record UserResponse(
		Long id,
		String name,
		String email,
		@JsonProperty("created_at") String createdAt,
		@JsonProperty("updated_at") String updatedAt
) {

	private static final DateTimeFormatter LARAVEL_TIMESTAMP = DateTimeFormatter
			.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'")
			.withZone(ZoneOffset.UTC);

	public static UserResponse from(User user) {
		return new UserResponse(
				user.getId(),
				user.getName(),
				user.getEmail(),
				formatTimestamp(user.getCreatedAt()),
				formatTimestamp(user.getUpdatedAt())
		);
	}

	private static String formatTimestamp(LocalDateTime value) {
		if (value == null) {
			return null;
		}

		return LARAVEL_TIMESTAMP.format(value.atZone(ZoneOffset.UTC));
	}

}

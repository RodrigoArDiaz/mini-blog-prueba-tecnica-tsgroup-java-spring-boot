package com.rodrigo.miniblogapi.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MeResponse(
		@JsonProperty("user") UserResponse user
) {
}

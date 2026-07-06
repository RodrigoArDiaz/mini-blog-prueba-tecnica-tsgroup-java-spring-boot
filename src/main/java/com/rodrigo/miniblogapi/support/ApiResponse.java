package com.rodrigo.miniblogapi.support;

import org.springframework.http.ResponseEntity;

import java.util.Map;

public final class ApiResponse {

	private ApiResponse() {
	}

	public static <T> ResponseEntity<Map<String, T>> data(T data, int status) {
		return ResponseEntity.status(status).body(Map.of("data", data));
	}

	public static <T> ResponseEntity<Map<String, T>> data(T data) {
		return data(data, 200);
	}

}

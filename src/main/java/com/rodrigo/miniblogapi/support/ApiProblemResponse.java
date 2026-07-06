package com.rodrigo.miniblogapi.support;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ApiProblemResponse {

	private ApiProblemResponse() {
	}

	public static ResponseEntity<Map<String, Object>> make(
			int status,
			String detail,
			Map<String, Object> extensions,
			String title,
			String type
	) {
		Map<String, Object> problem = new LinkedHashMap<>();
		problem.put("type", type != null ? type : "");
		problem.put("title", title != null ? title : "Error");
		problem.put("status", status);
		problem.put("detail", detail);

		if (extensions != null) {
			problem.putAll(extensions);
		}

		return ResponseEntity.status(status)
				.header(HttpHeaders.CONTENT_TYPE, "application/problem+json")
				.body(problem);
	}

	public static ResponseEntity<Map<String, Object>> make(int status, String detail) {
		return make(status, detail, null, null, null);
	}

}

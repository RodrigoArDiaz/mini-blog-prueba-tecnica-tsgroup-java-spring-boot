package com.rodrigo.miniblogapi.support;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ProblemTypes {

	public static final String VALIDATION = "validation-error";

	public static final String INVALID_CREDENTIALS = "invalid-credentials";

	public static final String UNAUTHORIZED = "unauthorized";

	private final String appUrl;

	public ProblemTypes(@Value("${app.url}") String appUrl) {
		this.appUrl = appUrl.replaceAll("/$", "");
	}

	public String validation() {
		return uri(VALIDATION);
	}

	public String invalidCredentials() {
		return uri(INVALID_CREDENTIALS);
	}

	public String unauthorized() {
		return uri(UNAUTHORIZED);
	}

	private String uri(String slug) {
		return appUrl + "/problems/" + slug;
	}

}

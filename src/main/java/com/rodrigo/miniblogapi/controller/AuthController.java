package com.rodrigo.miniblogapi.controller;

import com.rodrigo.miniblogapi.dto.request.LoginRequest;
import com.rodrigo.miniblogapi.dto.request.RegisterRequest;
import com.rodrigo.miniblogapi.dto.response.AuthResponse;
import com.rodrigo.miniblogapi.dto.response.MeResponse;
import com.rodrigo.miniblogapi.security.AuthenticatedUser;
import com.rodrigo.miniblogapi.service.AuthService;
import com.rodrigo.miniblogapi.support.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/register")
	public ResponseEntity<Map<String, AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
		AuthResponse response = authService.register(
				request.name(),
				request.email(),
				request.password()
		);

		return ApiResponse.data(response, 201);
	}

	@PostMapping("/login")
	public ResponseEntity<Map<String, AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
		AuthResponse response = authService.login(request.email(), request.password());

		return ApiResponse.data(response);
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(@AuthenticationPrincipal AuthenticatedUser authenticatedUser) {
		authService.logout(authenticatedUser);

		return ResponseEntity.noContent().build();
	}

	@GetMapping("/me")
	public ResponseEntity<Map<String, MeResponse>> me(@AuthenticationPrincipal AuthenticatedUser authenticatedUser) {
		return ApiResponse.data(authService.me(authenticatedUser));
	}

}

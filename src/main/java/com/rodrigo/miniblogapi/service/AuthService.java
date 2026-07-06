package com.rodrigo.miniblogapi.service;

import com.rodrigo.miniblogapi.dto.response.AuthResponse;
import com.rodrigo.miniblogapi.dto.response.MeResponse;
import com.rodrigo.miniblogapi.dto.response.UserResponse;
import com.rodrigo.miniblogapi.entity.User;
import com.rodrigo.miniblogapi.exception.InvalidCredentialsException;
import com.rodrigo.miniblogapi.exception.ValidationErrorsException;
import com.rodrigo.miniblogapi.repository.UserRepository;
import com.rodrigo.miniblogapi.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserRepository userRepository;

	private final TokenService tokenService;

	private final PasswordEncoder passwordEncoder;

	@Transactional
	public AuthResponse register(String name, String email, String password) {
		if (userRepository.existsByEmail(email)) {
			throw new ValidationErrorsException(Map.of(
					"email", List.of("The email has already been taken.")
			));
		}

		User user = new User();
		user.setName(name);
		user.setEmail(email);
		user.setPassword(passwordEncoder.encode(password));

		User saved = userRepository.save(user);
		String token = tokenService.createToken(saved);

		return new AuthResponse(UserResponse.from(saved), token);
	}

	@Transactional
	public AuthResponse login(String email, String password) {
		User user = userRepository.findByEmail(email)
				.filter(found -> passwordEncoder.matches(password, found.getPassword()))
				.orElseThrow(InvalidCredentialsException::new);

		String token = tokenService.createToken(user);

		return new AuthResponse(UserResponse.from(user), token);
	}

	@Transactional
	public void logout(AuthenticatedUser authenticatedUser) {
		tokenService.revokeToken(authenticatedUser.accessToken());
	}

	@Transactional(readOnly = true)
	public MeResponse me(AuthenticatedUser authenticatedUser) {
		return new MeResponse(UserResponse.from(authenticatedUser.user()));
	}

}

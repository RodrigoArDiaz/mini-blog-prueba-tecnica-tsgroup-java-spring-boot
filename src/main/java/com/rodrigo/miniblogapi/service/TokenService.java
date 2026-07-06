package com.rodrigo.miniblogapi.service;

import com.rodrigo.miniblogapi.entity.PersonalAccessToken;
import com.rodrigo.miniblogapi.entity.User;
import com.rodrigo.miniblogapi.repository.PersonalAccessTokenRepository;
import com.rodrigo.miniblogapi.repository.UserRepository;
import com.rodrigo.miniblogapi.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TokenService {

	private static final String TOKEN_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

	private static final int TOKEN_LENGTH = 40;

	private final SecureRandom secureRandom = new SecureRandom();

	private final PersonalAccessTokenRepository tokenRepository;

	private final UserRepository userRepository;

	@Transactional
	public String createToken(User user) {
		String plainText = generatePlainTextToken();

		PersonalAccessToken accessToken = new PersonalAccessToken();
		accessToken.setTokenableType(PersonalAccessToken.TOKENABLE_TYPE_USER);
		accessToken.setTokenableId(user.getId());
		accessToken.setName(PersonalAccessToken.TOKEN_NAME);
		accessToken.setToken(hashToken(plainText));

		PersonalAccessToken saved = tokenRepository.save(accessToken);

		return saved.getId() + "|" + plainText;
	}

	@Transactional(readOnly = true)
	public Optional<AuthenticatedUser> authenticate(String bearerToken) {
		if (bearerToken == null || bearerToken.isBlank()) {
			return Optional.empty();
		}

		int separatorIndex = bearerToken.indexOf('|');
		if (separatorIndex <= 0 || separatorIndex == bearerToken.length() - 1) {
			return Optional.empty();
		}

		long tokenId;
		try {
			tokenId = Long.parseLong(bearerToken.substring(0, separatorIndex));
		}
		catch (NumberFormatException exception) {
			return Optional.empty();
		}

		String plainText = bearerToken.substring(separatorIndex + 1);
		String hashedToken = hashToken(plainText);

		return tokenRepository.findByIdAndToken(tokenId, hashedToken)
				.filter(this::isValidToken)
				.flatMap(accessToken -> userRepository.findById(accessToken.getTokenableId())
						.map(user -> new AuthenticatedUser(user, accessToken)));
	}

	@Transactional
	public void revokeToken(PersonalAccessToken accessToken) {
		tokenRepository.delete(accessToken);
	}

	private boolean isValidToken(PersonalAccessToken accessToken) {
		if (!PersonalAccessToken.TOKENABLE_TYPE_USER.equals(accessToken.getTokenableType())) {
			return false;
		}

		LocalDateTime expiresAt = accessToken.getExpiresAt();
		return expiresAt == null || expiresAt.isAfter(LocalDateTime.now());
	}

	private String generatePlainTextToken() {
		StringBuilder token = new StringBuilder(TOKEN_LENGTH);
		for (int i = 0; i < TOKEN_LENGTH; i++) {
			token.append(TOKEN_CHARS.charAt(secureRandom.nextInt(TOKEN_CHARS.length())));
		}
		return token.toString();
	}

	private String hashToken(String plainText) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hash = digest.digest(plainText.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(hash);
		}
		catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("SHA-256 not available", exception);
		}
	}

}

package com.rodrigo.miniblogapi.service;

import com.rodrigo.miniblogapi.entity.PersonalAccessToken;
import com.rodrigo.miniblogapi.entity.User;
import com.rodrigo.miniblogapi.repository.PersonalAccessTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class TokenService {

	private static final String TOKEN_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

	private static final int TOKEN_LENGTH = 40;

	private final SecureRandom secureRandom = new SecureRandom();

	private final PersonalAccessTokenRepository tokenRepository;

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

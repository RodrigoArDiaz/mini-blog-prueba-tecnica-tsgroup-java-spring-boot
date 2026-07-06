package com.rodrigo.miniblogapi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "personal_access_tokens")
@Getter
@Setter
@NoArgsConstructor
public class PersonalAccessToken {

	public static final String TOKENABLE_TYPE_USER = "App\\Models\\User";

	public static final String TOKEN_NAME = "auth-token";

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "tokenable_type", nullable = false)
	private String tokenableType;

	@Column(name = "tokenable_id", nullable = false)
	private Long tokenableId;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false, unique = true, length = 64)
	private String token;

	@Column(columnDefinition = "TEXT")
	private String abilities;

	@Column(name = "last_used_at")
	private LocalDateTime lastUsedAt;

	@Column(name = "expires_at")
	private LocalDateTime expiresAt;

	@Column(name = "created_at")
	private LocalDateTime createdAt;

	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	@PrePersist
	void onCreate() {
		LocalDateTime now = LocalDateTime.now();
		createdAt = now;
		updatedAt = now;
	}

	@PreUpdate
	void onUpdate() {
		updatedAt = LocalDateTime.now();
	}

}

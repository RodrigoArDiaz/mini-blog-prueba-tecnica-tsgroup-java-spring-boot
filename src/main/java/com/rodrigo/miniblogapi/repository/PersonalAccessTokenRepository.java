package com.rodrigo.miniblogapi.repository;

import com.rodrigo.miniblogapi.entity.PersonalAccessToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonalAccessTokenRepository extends JpaRepository<PersonalAccessToken, Long> {

	Optional<PersonalAccessToken> findByIdAndToken(Long id, String token);

	long count();

}

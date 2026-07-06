package com.rodrigo.miniblogapi.repository;

import com.rodrigo.miniblogapi.entity.PersonalAccessToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonalAccessTokenRepository extends JpaRepository<PersonalAccessToken, Long> {
}

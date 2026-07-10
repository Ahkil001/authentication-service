package com.auth.repo;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.auth.entity.RefreshToken;
import com.auth.entity.Users;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

	Optional<RefreshToken> findByToken(String token);

	Optional<RefreshToken> findByUser(Users user);

	void deleteByUser(Users user);

}
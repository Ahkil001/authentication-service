package com.auth.service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.auth.entity.RefreshToken;
import com.auth.entity.Users;
import com.auth.repo.RefreshTokenRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class RefreshTokenServiceImpl implements RefreshTokenService {

	private final RefreshTokenRepository refreshTokenRepository;

	@Value("${jwt.refresh-expiration}")
	private long refreshExpiration;

	@Override
	public RefreshToken createRefreshToken(Users user) {

		// Optional: Delete existing token so each user has only one active refresh
		// token
		refreshTokenRepository.deleteByUser(user);

		RefreshToken refreshToken = RefreshToken.builder().token(UUID.randomUUID().toString()).user(user)
				.expiryAt(LocalDateTime.now().plusSeconds(refreshExpiration / 1000)).revoked(false)
				.createdAt(Timestamp.valueOf(LocalDateTime.now())).build();

		return refreshTokenRepository.save(refreshToken);
	}

	@Override
	public RefreshToken verifyRefreshToken(String token) {

		RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
				.orElseThrow(() -> new RuntimeException("Invalid refresh token."));

		if (Boolean.TRUE.equals(refreshToken.getRevoked())) {
			throw new RuntimeException("Refresh token has been revoked.");
		}

		if (refreshToken.getExpiryAt().isBefore(LocalDateTime.now())) {
			throw new RuntimeException("Refresh token has expired.");
		}

		return refreshToken;
	}

	@Override
	public void revokeRefreshToken(String token) {

		RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
				.orElseThrow(() -> new RuntimeException("Refresh token not found."));

		refreshToken.setRevoked(true);

		refreshTokenRepository.save(refreshToken);
	}
}
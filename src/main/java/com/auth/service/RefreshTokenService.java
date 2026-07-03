package com.auth.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.auth.entity.RefreshToken;
import com.auth.entity.User;
import com.auth.repo.RefreshTokenRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

	private final RefreshTokenRepository refreshTokenRepository;

	public RefreshToken createRefreshToken(User user) {

		RefreshToken token = RefreshToken.builder().token(UUID.randomUUID().toString())
				.expiryDate(LocalDateTime.now().plusDays(7)).revoked(false).user(user).build();

		return refreshTokenRepository.save(token);
	}

	public RefreshToken verifyRefreshToken(String token) {

		RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
				.orElseThrow(() -> new RuntimeException("Invalid Refresh Token"));

		if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
			throw new RuntimeException("Refresh Token Expired");
		}

		if (Boolean.TRUE.equals(refreshToken.getRevoked())) {
			throw new RuntimeException("Refresh Token Revoked");
		}

		return refreshToken;
	}

	public void revokeToken(String token) {

		RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
				.orElseThrow(() -> new RuntimeException("Invalid Refresh Token"));

		refreshToken.setRevoked(true);

		refreshTokenRepository.save(refreshToken);
	}
}
package com.assessment.service;

import com.assessment.dto.TokenResponse;
import com.assessment.entity.User;
import com.assessment.repository.UserRepository;
import com.assessment.security.InMemoryRefreshTokenStore;
import com.assessment.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenService {

	private final JwtProvider jwtProvider;
	private final InMemoryRefreshTokenStore refreshTokenStore;
	private final UserRepository userRepository;

	@Value("${app.jwt.access-ttl-seconds:900}")
	private long accessTtlSeconds;

	@Value("${app.jwt.refresh-ttl-days:7}")
	private int refreshTtlDays;

	public TokenResponse issueTokenPair(User user) {
		refreshTokenStore.deleteAllByUsername(user.getUsername());
		String accessToken = jwtProvider.generateAccessToken(user.getUsername(), user.getRole());
		String refreshValue = UUID.randomUUID().toString();
		Instant expiresAt = Instant.now().plusSeconds(refreshTtlDays * 86400L);
		refreshTokenStore.save(refreshValue, user.getUsername(), expiresAt);
		String signedRefresh = jwtProvider.signRefreshToken(refreshValue);
		return TokenResponse.builder()
				.accessToken(accessToken)
				.refreshToken(signedRefresh)
				.tokenType("Bearer")
				.expiresIn(accessTtlSeconds)
				.build();
	}

	public TokenResponse rotateRefreshToken(String signedRefreshToken) {
		String rawValue = jwtProvider.parseRefreshToken(signedRefreshToken);
		if (rawValue == null) {
			return null;
		}
		return refreshTokenStore.findByTokenValue(rawValue)
				.filter(entry -> entry.expiresAt().isAfter(Instant.now()))
				.flatMap(entry -> {
					refreshTokenStore.deleteByTokenValue(rawValue);
					return userRepository.findByUsername(entry.username())
							.map(this::issueTokenPair);
				})
				.orElse(null);
	}

	@Async
	public void revokeByUser(User user) {
		refreshTokenStore.deleteAllByUsername(user.getUsername());
	}
}

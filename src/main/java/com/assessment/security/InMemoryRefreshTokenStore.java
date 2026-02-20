package com.assessment.security;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryRefreshTokenStore {

	private final ConcurrentHashMap<String, RefreshTokenEntry> store = new ConcurrentHashMap<>();

	public void save(String tokenValue, String username, Instant expiresAt) {
		store.put(tokenValue, new RefreshTokenEntry(username, expiresAt));
	}

	public Optional<RefreshTokenEntry> findByTokenValue(String tokenValue) {
		return Optional.ofNullable(store.get(tokenValue));
	}

	public void deleteByTokenValue(String tokenValue) {
		store.remove(tokenValue);
	}

	public void deleteAllByUsername(String username) {
		store.entrySet().removeIf(e -> username.equals(e.getValue().username()));
	}

	public record RefreshTokenEntry(String username, Instant expiresAt) {}
}

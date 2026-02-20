package com.assessment.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtProvider {

	@Value("${app.jwt.secret:defaultSecretKeyThatShouldBeAtLeast256BitsLongForHs256}")
	private String secret;

	@Value("${app.jwt.access-ttl-seconds:900}")
	private long accessTtlSeconds;

	@Value("${app.jwt.refresh-ttl-days:7}")
	private int refreshTtlDays;

	private SecretKey getKey() {
		return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}

	public String generateAccessToken(String username, String role) {
		Date expiry = new Date(System.currentTimeMillis() + accessTtlSeconds * 1000);
		return Jwts.builder()
				.subject(username)
				.claim("role", role)
				.claim("type", "access")
				.expiration(expiry)
				.signWith(getKey())
				.compact();
	}

	public String signRefreshToken(String payload) {
		Date expiry = new Date(System.currentTimeMillis() + refreshTtlDays * 86400L * 1000);
		return Jwts.builder()
				.subject(payload)
				.claim("type", "refresh")
				.expiration(expiry)
				.signWith(getKey())
				.compact();
	}

	public String parseRefreshToken(String token) {
		try {
			Claims claims = Jwts.parser().verifyWith(getKey()).build().parseSignedClaims(token).getPayload();
			if (!"refresh".equals(claims.get("type"))) {
				return null;
			}
			return claims.getSubject();
		} catch (JwtException e) {
			return null;
		}
	}

	public JwtClaims parseAccessToken(String token) {
		try {
			Claims claims = Jwts.parser().verifyWith(getKey()).build().parseSignedClaims(token).getPayload();
			if (!"access".equals(claims.get("type"))) {
				return null;
			}
			return new JwtClaims(claims.getSubject(), (String) claims.get("role"));
		} catch (JwtException e) {
			return null;
		}
	}

	public record JwtClaims(String username, String role) {}
}

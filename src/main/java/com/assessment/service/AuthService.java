package com.assessment.service;

import com.assessment.dto.LoginRequest;
import com.assessment.dto.RegisterRequest;
import com.assessment.dto.TokenResponse;
import com.assessment.entity.User;
import com.assessment.exception.ConflictException;
import com.assessment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final TokenService tokenService;

	public TokenResponse register(RegisterRequest request) {
		if (userRepository.findByUsername(request.getUsername()).isPresent()) {
			throw new ConflictException("Username already taken");
		}
		String role = (request.getRole() != null && !request.getRole().isBlank())
				? request.getRole().toUpperCase() : "USER";
		if (!"USER".equals(role) && !"ADMIN".equals(role)) {
			role = "USER";
		}
		User user = User.builder()
				.username(request.getUsername())
				.password(passwordEncoder.encode(request.getPassword()))
				.role(role)
				.build();
		user = userRepository.save(user);
		return tokenService.issueTokenPair(user);
	}

	public TokenResponse login(LoginRequest request) {
		return userRepository.findByUsername(request.getUsername())
				.filter(u -> passwordEncoder.matches(request.getPassword(), u.getPassword()))
				.map(tokenService::issueTokenPair)
				.orElse(null);
	}

	public TokenResponse refresh(String refreshToken) {
		return tokenService.rotateRefreshToken(refreshToken);
	}
}

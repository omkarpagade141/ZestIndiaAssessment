package com.assessment.controller;

import com.assessment.config.ApiVersionConfig;
import com.assessment.dto.LoginRequest;
import com.assessment.dto.RefreshRequest;
import com.assessment.dto.RegisterRequest;
import com.assessment.dto.TokenResponse;
import com.assessment.exception.InvalidCredentialsException;
import com.assessment.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiVersionConfig.API_AUTH)
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;

	@PostMapping("/register")
	@Operation(summary = "Register a new user and get tokens")
	public ResponseEntity<TokenResponse> register(@Valid @RequestBody RegisterRequest request) {
		TokenResponse response = authService.register(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PostMapping("/login")
	@Operation(summary = "Login and get tokens")
	public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
		TokenResponse response = authService.login(request);
		if (response == null) {
			throw new InvalidCredentialsException("Invalid username or password");
		}
		return ResponseEntity.ok(response);
	}

	@PostMapping("/refresh")
	@Operation(summary = "Refresh access token")
	public ResponseEntity<TokenResponse> refresh(@Valid @RequestBody RefreshRequest request) {
		TokenResponse response = authService.refresh(request.getRefreshToken());
		if (response == null) {
			throw new InvalidCredentialsException("Invalid or expired refresh token");
		}
		return ResponseEntity.ok(response);
	}
}

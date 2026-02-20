package com.assessment.config;

import com.assessment.entity.User;
import com.assessment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoader implements ApplicationRunner {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	public void run(ApplicationArguments args) {
		if (userRepository.findByUsername("admin").isEmpty()) {
			userRepository.save(User.builder()
					.username("admin")
					.password(passwordEncoder.encode("admin123"))
					.role("ADMIN")
					.build());
		}
		if (userRepository.findByUsername("user").isEmpty()) {
			userRepository.save(User.builder()
					.username("user")
					.password(passwordEncoder.encode("user123"))
					.role("USER")
					.build());
		}
	}
}

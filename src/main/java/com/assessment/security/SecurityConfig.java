package com.assessment.security;

import com.assessment.config.ApiVersionConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final JwtAuthFilter jwtAuthFilter;

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http
				.csrf(csrf -> csrf.disable())
				.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(a -> a
						.requestMatchers(ApiVersionConfig.API_AUTH + "/register", ApiVersionConfig.API_AUTH + "/login", ApiVersionConfig.API_AUTH + "/refresh").permitAll()
						.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
						.requestMatchers(HttpMethod.GET, ApiVersionConfig.API_PRODUCTS).hasAnyRole("USER", "ADMIN")
						.requestMatchers(HttpMethod.GET, ApiVersionConfig.API_PRODUCTS + "/*").hasAnyRole("USER", "ADMIN")
						.requestMatchers(HttpMethod.GET, ApiVersionConfig.API_PRODUCTS + "/*/items").hasAnyRole("USER", "ADMIN")
						.requestMatchers(HttpMethod.POST, ApiVersionConfig.API_PRODUCTS).hasRole("ADMIN")
						.requestMatchers(HttpMethod.PUT, ApiVersionConfig.API_PRODUCTS + "/*").hasRole("ADMIN")
						.requestMatchers(HttpMethod.DELETE, ApiVersionConfig.API_PRODUCTS + "/*").hasRole("ADMIN")
						.anyRequest().authenticated())
				.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}

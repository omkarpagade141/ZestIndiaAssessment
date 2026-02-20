package com.assessment.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

	@Value("${app.cors.allowed-origins:*}")
	private String allowedOrigins;

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		String[] origins = allowedOrigins.trim().split(",\\s*");
		boolean allowAll = origins.length == 1 && "*".equals(origins[0].trim());
		var mapping = registry.addMapping("/api/**")
				.allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
				.allowedHeaders("*")
				.allowCredentials(true);
		if (allowAll) {
			mapping.allowedOriginPatterns("*");
		} else {
			mapping.allowedOrigins(origins);
		}
	}
}

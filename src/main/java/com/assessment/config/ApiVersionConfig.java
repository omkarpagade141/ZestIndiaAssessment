package com.assessment.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiVersionConfig {
    public static final String API_VERSION = "/api/v1";
    public static final String API_AUTH = API_VERSION + "/auth";
    public static final String API_PRODUCTS = API_VERSION + "/products";
}


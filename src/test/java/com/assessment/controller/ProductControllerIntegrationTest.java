package com.assessment.controller;

import com.assessment.dto.LoginRequest;
import com.assessment.dto.TokenResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	private String accessToken;

	@BeforeEach
	void login() throws Exception {
		LoginRequest login = new LoginRequest("admin", "admin123");
		ResultActions result = mockMvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(login)));
		TokenResponse tokenResponse = objectMapper.readValue(
				result.andReturn().getResponse().getContentAsString(), TokenResponse.class);
		accessToken = tokenResponse.getAccessToken();
	}

	@Test
	void listProducts_returnsPaginated() throws Exception {
		mockMvc.perform(get("/api/v1/products")
						.header("Authorization", "Bearer " + accessToken)
						.param("page", "0")
						.param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray())
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(10));
	}

	@Test
	void getById_notFound_returns404() throws Exception {
		mockMvc.perform(get("/api/v1/products/99999")
						.header("Authorization", "Bearer " + accessToken))
				.andExpect(status().isNotFound());
	}

	@Test
	void create_returns201() throws Exception {
		String body = "{\"productName\":\"Test Product\"}";
		mockMvc.perform(post("/api/v1/products")
						.header("Authorization", "Bearer " + accessToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.productName").value("Test Product"))
				.andExpect(jsonPath("$.id").exists());
	}

	@Test
	void create_withoutAuth_returns403() throws Exception {
		String body = "{\"productName\":\"Test\"}";
		mockMvc.perform(post("/api/v1/products")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isForbidden());
	}

	@Test
	void getItems_returnsList() throws Exception {
		String createBody = "{\"productName\":\"For Items\"}";
		String createResponse = mockMvc.perform(post("/api/v1/products")
						.header("Authorization", "Bearer " + accessToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(createBody))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		Integer id = objectMapper.readTree(createResponse).get("id").asInt();

		mockMvc.perform(get("/api/v1/products/" + id + "/items")
						.header("Authorization", "Bearer " + accessToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray());
	}
}

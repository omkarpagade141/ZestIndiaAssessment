package com.assessment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

	@NotBlank
	@Size(min = 1, max = 100)
	private String username;

	@NotBlank
	@Size(min = 6, max = 100)
	private String password;

	/** Role: USER or ADMIN. Defaults to USER if not provided. */
	private String role = "USER";
}

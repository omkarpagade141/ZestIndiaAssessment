package com.assessment.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ApiError {

	private Instant timestamp;
	private int status;
	private String error;
	private String path;
	private String message;
	private List<FieldErrorDto> fieldErrors;

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class FieldErrorDto {
		private String field;
		private String message;
	}
}

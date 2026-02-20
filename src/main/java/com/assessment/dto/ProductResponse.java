package com.assessment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {

	private Integer id;
	private String productName;
	private String createdBy;
	private Instant createdOn;
	private String modifiedBy;
	private Instant modifiedOn;
}

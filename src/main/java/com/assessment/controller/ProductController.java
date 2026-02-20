package com.assessment.controller;

import com.assessment.config.ApiVersionConfig;
import com.assessment.dto.PageResponse;
import com.assessment.dto.ProductRequest;
import com.assessment.dto.ProductResponse;
import com.assessment.exception.ResourceNotFoundException;
import com.assessment.service.ItemService;
import com.assessment.service.ProductService;
import com.assessment.dto.ItemResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiVersionConfig.API_PRODUCTS)
@RequiredArgsConstructor
public class ProductController {

	private final ProductService productService;
	private final ItemService itemService;

	@GetMapping
	@Operation(summary = "List products with pagination")
	@SecurityRequirement(name = "bearer")
	public ResponseEntity<PageResponse<ProductResponse>> list(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size,
			@RequestParam(defaultValue = "createdOn") String sortBy,
			@RequestParam(defaultValue = "desc") String sortDir) {
		Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
		Pageable pageable = PageRequest.of(page, size, sort);
		return ResponseEntity.ok(productService.findAll(pageable));
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get product by id")
	@SecurityRequirement(name = "bearer")
	public ResponseEntity<ProductResponse> getById(@PathVariable Integer id) {
		return productService.findById(id)
				.map(ResponseEntity::ok)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
	}

	@PostMapping
	@Operation(summary = "Create product")
	@SecurityRequirement(name = "bearer")
	public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request,
												   @AuthenticationPrincipal UserDetails user) {
		String username = user != null ? user.getUsername() : "system";
		ProductResponse created = productService.create(request, username);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	@PutMapping("/{id}")
	@Operation(summary = "Update product")
	@SecurityRequirement(name = "bearer")
	public ResponseEntity<ProductResponse> update(@PathVariable Integer id,
												  @Valid @RequestBody ProductRequest request,
												  @AuthenticationPrincipal UserDetails user) {
		String username = user != null ? user.getUsername() : "system";
		return productService.update(id, request, username)
				.map(ResponseEntity::ok)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Delete product")
	@SecurityRequirement(name = "bearer")
	public ResponseEntity<Void> delete(@PathVariable Integer id) {
		if (!productService.deleteById(id)) {
			throw new ResourceNotFoundException("Product not found: " + id);
		}
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{id}/items")
	@Operation(summary = "Get items for a product")
	@SecurityRequirement(name = "bearer")
	public ResponseEntity<List<ItemResponse>> getItems(@PathVariable Integer id) {
		List<ItemResponse> items = itemService.getItemsByProductId(id);
		return ResponseEntity.ok(items);
	}
}

package com.assessment.service;

import com.assessment.dto.PageResponse;
import com.assessment.dto.ProductRequest;
import com.assessment.dto.ProductResponse;
import com.assessment.entity.Product;
import com.assessment.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {

	private final ProductRepository productRepository;

	@Transactional(readOnly = true)
	public PageResponse<ProductResponse> findAll(Pageable pageable) {
		Page<Product> page = productRepository.findAll(pageable);
		return PageResponse.<ProductResponse>builder()
				.content(page.getContent().stream().map(this::toResponse).toList())
				.page(page.getNumber())
				.size(page.getSize())
				.totalElements(page.getTotalElements())
				.totalPages(page.getTotalPages())
				.first(page.isFirst())
				.last(page.isLast())
				.build();
	}

	@Transactional(readOnly = true)
	public Optional<ProductResponse> findById(Integer id) {
		return productRepository.findById(id).map(this::toResponse);
	}

	@Transactional
	public ProductResponse create(ProductRequest request, String username) {
		Product product = Product.builder()
				.productName(request.getProductName())
				.createdBy(username)
				.createdOn(Instant.now())
				.build();
		product = productRepository.save(product);
		return toResponse(product);
	}

	@Transactional
	public Optional<ProductResponse> update(Integer id, ProductRequest request, String username) {
		return productRepository.findById(id)
				.map(p -> {
					p.setProductName(request.getProductName());
					p.setModifiedBy(username);
					p.setModifiedOn(Instant.now());
					return productRepository.save(p);
				})
				.map(this::toResponse);
	}

	@Transactional
	public boolean deleteById(Integer id) {
		if (!productRepository.existsById(id)) {
			return false;
		}
		productRepository.deleteById(id);
		return true;
	}

	private ProductResponse toResponse(Product p) {
		return ProductResponse.builder()
				.id(p.getId())
				.productName(p.getProductName())
				.createdBy(p.getCreatedBy())
				.createdOn(p.getCreatedOn())
				.modifiedBy(p.getModifiedBy())
				.modifiedOn(p.getModifiedOn())
				.build();
	}
}

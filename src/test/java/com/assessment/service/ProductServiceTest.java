package com.assessment.service;

import com.assessment.dto.ProductRequest;
import com.assessment.dto.ProductResponse;
import com.assessment.entity.Product;
import com.assessment.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

	@Mock
	private ProductRepository productRepository;

	@InjectMocks
	private ProductService productService;

	private Product product;

	@BeforeEach
	void setUp() {
		product = Product.builder()
				.id(1)
				.productName("Widget")
				.createdBy("admin")
				.createdOn(Instant.now())
				.build();
	}

	@Test
	void findAll_returnsPage() {
		PageRequest pageable = PageRequest.of(0, 20);
		when(productRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(product), pageable, 1));

		var result = productService.findAll(pageable);

		assertThat(result.getContent()).hasSize(1);
		assertThat(result.getContent().get(0).getProductName()).isEqualTo("Widget");
		assertThat(result.getTotalElements()).isEqualTo(1);
	}

	@Test
	void findById_exists() {
		when(productRepository.findById(1)).thenReturn(Optional.of(product));

		Optional<ProductResponse> result = productService.findById(1);

		assertThat(result).isPresent();
		assertThat(result.get().getId()).isEqualTo(1);
		assertThat(result.get().getProductName()).isEqualTo("Widget");
	}

	@Test
	void findById_notExists() {
		when(productRepository.findById(99)).thenReturn(Optional.empty());

		Optional<ProductResponse> result = productService.findById(99);

		assertThat(result).isEmpty();
	}

	@Test
	void create_savesAndReturns() {
		ProductRequest request = ProductRequest.builder().productName("New Product").build();
		when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
			Product p = inv.getArgument(0);
			p.setId(2);
			return p;
		});

		ProductResponse response = productService.create(request, "admin");

		assertThat(response.getProductName()).isEqualTo("New Product");
		assertThat(response.getCreatedBy()).isEqualTo("admin");
		verify(productRepository).save(any(Product.class));
	}

	@Test
	void update_exists() {
		ProductRequest request = ProductRequest.builder().productName("Updated").build();
		when(productRepository.findById(1)).thenReturn(Optional.of(product));
		when(productRepository.save(any(Product.class))).thenReturn(product);

		Optional<ProductResponse> result = productService.update(1, request, "admin");

		assertThat(result).isPresent();
		verify(productRepository).save(product);
	}

	@Test
	void update_notExists() {
		ProductRequest request = ProductRequest.builder().productName("Updated").build();
		when(productRepository.findById(99)).thenReturn(Optional.empty());

		Optional<ProductResponse> result = productService.update(99, request, "admin");

		assertThat(result).isEmpty();
		verify(productRepository, org.mockito.Mockito.never()).save(any());
	}

	@Test
	void deleteById_exists() {
		when(productRepository.existsById(1)).thenReturn(true);

		boolean deleted = productService.deleteById(1);

		assertThat(deleted).isTrue();
		verify(productRepository).deleteById(1);
	}

	@Test
	void deleteById_notExists() {
		when(productRepository.existsById(99)).thenReturn(false);

		boolean deleted = productService.deleteById(99);

		assertThat(deleted).isFalse();
		verify(productRepository, org.mockito.Mockito.never()).deleteById(any());
	}
}

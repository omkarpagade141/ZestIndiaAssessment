package com.assessment.service;

import com.assessment.dto.ItemResponse;
import com.assessment.entity.Item;
import com.assessment.entity.Product;
import com.assessment.repository.ItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

	@Mock
	private ItemRepository itemRepository;

	@InjectMocks
	private ItemService itemService;

	@Test
	void getItemsByProductId_returnsMappedList() {
		Product p = Product.builder().id(1).build();
		Item item = Item.builder().id(10).product(p).quantity(5).build();
		when(itemRepository.findByProductId(1)).thenReturn(List.of(item));

		List<ItemResponse> result = itemService.getItemsByProductId(1);

		assertThat(result).hasSize(1);
		assertThat(result.get(0).getId()).isEqualTo(10);
		assertThat(result.get(0).getProductId()).isEqualTo(1);
		assertThat(result.get(0).getQuantity()).isEqualTo(5);
	}

	@Test
	void getItemsByProductId_empty() {
		when(itemRepository.findByProductId(1)).thenReturn(List.of());

		List<ItemResponse> result = itemService.getItemsByProductId(1);

		assertThat(result).isEmpty();
	}
}

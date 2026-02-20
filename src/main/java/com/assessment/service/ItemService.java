package com.assessment.service;

import com.assessment.dto.ItemResponse;
import com.assessment.entity.Item;
import com.assessment.entity.Product;
import com.assessment.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemService {

	private final ItemRepository itemRepository;

	@Transactional(readOnly = true)
	public List<ItemResponse> getItemsByProductId(Integer productId) {
		return itemRepository.findByProductId(productId).stream()
				.map(this::toResponse)
				.collect(Collectors.toList());
	}

	private ItemResponse toResponse(Item item) {
		return ItemResponse.builder()
				.id(item.getId())
				.productId(item.getProduct() != null ? item.getProduct().getId() : null)
				.quantity(item.getQuantity())
				.build();
	}
}

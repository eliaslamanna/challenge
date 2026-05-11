package com.example.demo.ecommerce.lineItem.service;

import com.example.demo.ecommerce.cart.repository.LineItem;
import com.example.demo.ecommerce.lineItem.repository.LineItemRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class LineItemService {

	private final LineItemRepository lineItemRepository;

	public LineItem save(LineItem lineItem) {
		var savedLineItem = lineItemRepository.save(lineItem);

		log.info("Saved line item {} for cart {}", savedLineItem.getId(), lineItem.getCart().getId());
		return savedLineItem;
	}

	public void delete(LineItem lineItem) {
		lineItemRepository.delete(lineItem);
		log.info("Deleted line item {} for cart {}", lineItem.getId(), lineItem.getCart().getId());
	}

}

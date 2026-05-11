package com.example.demo.ecommerce.lineItem.service;

import com.example.demo.ecommerce.cart.repository.Cart;
import com.example.demo.ecommerce.cart.repository.LineItem;
import com.example.demo.ecommerce.lineItem.repository.LineItemRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LineItemServiceTest {

	@Mock
	LineItemRepository lineItemRepository;

	@InjectMocks
	LineItemService lineItemService;

	@Test
	@DisplayName("save returns the entity returned by the repository (with generated id)")
	void save_returns_persisted_entity() {
		var cart = new Cart();
		cart.setId("cart-1");
		var line = LineItem.builder().cart(cart).productCode("P").quantity(1).unitPrice(150f).build();
		var saved = LineItem.builder().id("line-1").cart(cart).productCode("P").quantity(1).unitPrice(150f).build();
		when(lineItemRepository.save(any(LineItem.class))).thenReturn(saved);

		var result = lineItemService.save(line);

		assertThat(result.getId()).isEqualTo("line-1");
		verify(lineItemRepository).save(line);
	}

	@Test
	@DisplayName("delete delegates to the repository")
	void delete_delegates_to_repository() {
		var cart = new Cart();
		cart.setId("cart-1");
		var line = LineItem.builder().id("line-1").cart(cart).productCode("P").quantity(1).unitPrice(150f).build();

		lineItemService.delete(line);

		verify(lineItemRepository).delete(line);
	}

}

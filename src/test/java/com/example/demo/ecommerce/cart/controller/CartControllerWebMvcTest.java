package com.example.demo.ecommerce.cart.controller;

import com.example.demo.ecommerce.cart.dto.request.CartCreateRequest;
import com.example.demo.ecommerce.cart.dto.request.LineItemRequest;
import com.example.demo.ecommerce.cart.dto.response.CartResponse;
import com.example.demo.ecommerce.cart.dto.response.FinalizeCartResponse;
import com.example.demo.ecommerce.cart.repository.CartStatus;
import com.example.demo.ecommerce.cart.service.CartService;
import com.example.demo.ecommerce.exception.exceptions.BusinessRuleException;
import com.example.demo.ecommerce.exception.exceptions.NotFoundException;
import com.example.demo.ecommerce.exception.handler.RestExceptionHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("CartController (standalone MockMvc)")
class CartControllerWebMvcTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Mock
	private CartService cartService;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		var validator = new LocalValidatorFactoryBean();
		validator.afterPropertiesSet();
		mockMvc = MockMvcBuilders.standaloneSetup(new CartController(cartService))
				.setControllerAdvice(new RestExceptionHandler())
				.setValidator(validator)
				.build();
	}

	@Test
	@DisplayName("POST /carts returns 201 and cart id when creation succeeds")
	void create_returns_201() throws Exception {
		var body = new CartResponse("cid", "30123456", false, Instant.now(), CartStatus.OPEN, List.of());
		when(cartService.createCart(any(CartCreateRequest.class))).thenReturn(body);

		mockMvc.perform(post("/carts")
						.contentType(APPLICATION_JSON)
						.content("{\"dni\":\"30123456\",\"isSpecial\":false}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value("cid"));

		verify(cartService).createCart(any(CartCreateRequest.class));
	}

	@Test
	@DisplayName("POST /carts returns 400 when DNI is blank")
	void create_returns_400_when_dni_blank() throws Exception {
		mockMvc.perform(post("/carts")
						.contentType(APPLICATION_JSON)
						.content("{\"dni\":\"\",\"isSpecial\":false}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Error de validación"));
	}

	@Test
	@DisplayName("GET /carts/{id} returns 404 when the cart is not found")
	void get_returns_404_when_service_throws_not_found() throws Exception {
		when(cartService.getCart("missing")).thenThrow(new NotFoundException("Cart not found"));

		mockMvc.perform(get("/carts/missing"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Cart not found"));
	}

	@Test
	void finalize_returns_400_when_cart_empty() throws Exception {
		when(cartService.finalizeCart("cid")).thenThrow(new BusinessRuleException("Cart is empty"));

		mockMvc.perform(post("/carts/cid/finalize"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Cart is empty"));
	}

	@Test
	@DisplayName("POST /carts/{id}/finalize returns 200 and purchase payload when finalize succeeds")
	void finalize_returns_200() throws Exception {
		var resp = FinalizeCartResponse.builder()
				.purchaseId("pid")
				.dni("30123456")
				.finalizedAt(Instant.parse("2026-05-01T12:00:00Z"))
				.subtotalRaw(300d)
				.totalAmount(300d)
				.build();
		when(cartService.finalizeCart("cid")).thenReturn(resp);

		mockMvc.perform(post("/carts/cid/finalize"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.purchaseId").value("pid"));
	}

	@Test
	@DisplayName("DELETE /carts/{id} returns 204 and invokes the service")
	void delete_returns_204() throws Exception {
		mockMvc.perform(delete("/carts/cid"))
				.andExpect(status().isNoContent());
		verify(cartService).deleteCart("cid");
	}

	@Test
	@DisplayName("POST /carts/{id}/items returns 400 when unit price is below the minimum")
	void add_item_returns_400_when_price_too_low() throws Exception {
		mockMvc.perform(post("/carts/cid/items")
						.contentType(APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(new LineItemRequest("X", 1, 50f))))
				.andExpect(status().isBadRequest());
	}

}

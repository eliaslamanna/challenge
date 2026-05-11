package com.example.demo.ecommerce.cart.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.demo.ecommerce.cart.dto.request.CartCreateRequest;
import com.example.demo.ecommerce.cart.dto.request.LineItemRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
@DisplayName("Cart API (integration MockMvc)")
class CartControllerIntegrationTest {

	@Autowired
	private WebApplicationContext webApplicationContext;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
	}

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	@DisplayName("End-to-end: create cart, add item, finalize, then GET shows CLOSED cart with no items")
	void create_get_finalize_flow() throws Exception {
		var createJson = objectMapper.writeValueAsString(new CartCreateRequest("30123456", false));

		var createResult = mockMvc.perform(post("/carts")
						.contentType(MediaType.APPLICATION_JSON)
						.content(createJson))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").exists())
				.andExpect(jsonPath("$.dni").value("30123456"))
				.andReturn();

		var cartId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asText();

		mockMvc.perform(post("/carts/{id}/items", cartId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(new LineItemRequest("SKU-1", 2, 150f))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items", hasSize(1)));

		mockMvc.perform(post("/carts/{id}/finalize", cartId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.purchaseId").exists())
				.andExpect(jsonPath("$.totalAmount").value(300.0))
				.andExpect(jsonPath("$.items", hasSize(1)));

		mockMvc.perform(get("/carts/{id}", cartId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CLOSED"))
				.andExpect(jsonPath("$.items").isEmpty());
	}

}

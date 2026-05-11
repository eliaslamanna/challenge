package com.example.demo.ecommerce.cart.dto.response;

import com.example.demo.ecommerce.cart.repository.CartStatus;
import com.example.demo.ecommerce.lineItem.dto.LineItemResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {

	private String id;

	private String dni;

	@JsonProperty("isSpecial")
	private boolean special;

	private Instant createdAt;

	private CartStatus status;

	@Builder.Default
	private List<LineItemResponse> items = new ArrayList<>();

}

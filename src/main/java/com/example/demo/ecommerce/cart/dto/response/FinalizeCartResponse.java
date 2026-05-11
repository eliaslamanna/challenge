package com.example.demo.ecommerce.cart.dto.response;

import com.example.demo.ecommerce.lineItem.dto.LineItemResponse;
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
public class FinalizeCartResponse {

	private String purchaseId;

	private String dni;

	private Instant finalizedAt;

	private double subtotalRaw;

	private double totalAmount;

	@Builder.Default
	private List<LineItemResponse> items = new ArrayList<>();
	
}

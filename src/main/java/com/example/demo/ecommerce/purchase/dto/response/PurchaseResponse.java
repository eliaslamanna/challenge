package com.example.demo.ecommerce.purchase.dto.response;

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
public class PurchaseResponse {

	private String purchaseId;

	private String dni;

	private Instant finalizedAt;

	private float subtotalRaw;

	private float totalAmount;

	@Builder.Default
	private List<LineItemResponse> items = new ArrayList<>();

}

package com.example.demo.ecommerce.cart.pricing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PricingResult {

	private double subtotalRaw;

	private double totalAmount;

}

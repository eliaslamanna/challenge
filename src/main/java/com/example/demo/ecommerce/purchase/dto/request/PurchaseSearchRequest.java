package com.example.demo.ecommerce.purchase.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PurchaseSearchRequest {

	@NotBlank
	private String dni;

	private Instant from;

	private Instant to;

}

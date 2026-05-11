package com.example.demo.ecommerce.cart.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LineItemRequest {

	@NotBlank
	private String productCode;

	@NotNull
	@Positive
	private int quantity;

	@NotNull
	@DecimalMin(value = "100", message = "Price must be over 100")
	private Float unitPrice;

}

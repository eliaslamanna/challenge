package com.example.demo.ecommerce.lineItem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LineItemResponse {

	private String id;

	private String productCode;

	private int quantity;

	private float unitPrice;

}

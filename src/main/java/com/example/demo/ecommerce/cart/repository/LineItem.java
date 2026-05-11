package com.example.demo.ecommerce.cart.repository;

import com.example.demo.ecommerce.purchase.repository.Purchase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static jakarta.persistence.FetchType.LAZY;

@Entity
@Table(name = "line-item")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LineItem {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(length = 36, updatable = false, nullable = false)
	private String id;

	@ManyToOne(fetch = LAZY)
	@JoinColumn(name = "cart_id")
	private Cart cart;

	@ManyToOne(fetch = LAZY)
	@JoinColumn(name = "purchase_id")
	private Purchase purchase;

	@Column(name = "product_code", nullable = false, length = 64)
	private String productCode;

	@Column(nullable = false)
	private int quantity;

	@Column(name = "unit_price", nullable = false)
	private float unitPrice;

	public float getTotalPrice() {
		return quantity * unitPrice;
	}

}

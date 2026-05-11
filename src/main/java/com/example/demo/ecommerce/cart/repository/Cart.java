package com.example.demo.ecommerce.cart.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static com.example.demo.ecommerce.cart.repository.CartStatus.OPEN;
import static jakarta.persistence.CascadeType.ALL;
import static java.time.Instant.now;

@Entity
@Table(name = "carts")
@Getter
@Setter
@NoArgsConstructor
public class Cart {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(length = 36, updatable = false, nullable = false)
	private String id;

	@Column(nullable = false, length = 32)
	private String dni;

	@Column(name = "is_special", nullable = false)
	private boolean special;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = now();

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private CartStatus status = OPEN;

	@OneToMany(mappedBy = "cart", cascade = ALL, orphanRemoval = false)
	private List<LineItem> items = new ArrayList<>();

	public boolean cartContainsItem(String productCode) {
		return items.stream()
				.anyMatch(item -> item.getProductCode().equals(productCode));
	}

	public void addItem(LineItem lineItem) {
		items.stream()
				.filter(item -> item.getProductCode().equals(lineItem.getProductCode()))
				.findFirst()
				.ifPresentOrElse(
						item -> item.setQuantity(item.getQuantity() + lineItem.getQuantity()),
						() -> items.add(lineItem)
				);
	}

	public void removeItem(LineItem lineItem) {
		items.remove(lineItem);
	}

}

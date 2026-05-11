package com.example.demo.ecommerce.purchase.repository;

import com.example.demo.ecommerce.cart.repository.LineItem;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.CascadeType.ALL;
import static jakarta.persistence.GenerationType.UUID;

@Entity
@Table(name = "purchases")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Purchase {

	@Id
	@GeneratedValue(strategy = UUID)
	@Column(length = 36, updatable = false, nullable = false)
	private String id;

	@Column(nullable = false, length = 32)
	private String dni;

	@Column(name = "finalized_at", nullable = false)
	private Instant finalizedAt;

	@Column(name = "subtotal_raw", nullable = false)
	private double subtotalRaw;

	@Column(name = "total_amount", nullable = false)
	private double totalAmount;

	@OneToMany(mappedBy = "purchase", cascade = ALL)
	@Builder.Default
	private List<LineItem> items = new ArrayList<>();

}

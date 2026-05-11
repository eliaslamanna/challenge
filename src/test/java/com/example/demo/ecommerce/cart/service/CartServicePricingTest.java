package com.example.demo.ecommerce.cart.service;

import com.example.demo.ecommerce.cart.pricing.PricingResult;
import com.example.demo.ecommerce.cart.repository.CartRepository;
import com.example.demo.ecommerce.cart.repository.LineItem;
import com.example.demo.ecommerce.lineItem.service.LineItemService;
import com.example.demo.ecommerce.purchase.repository.PurchaseRepository;
import com.example.demo.ecommerce.purchase.service.PurchaseService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pricing rules")
class CartServicePricingTest {

	@Mock
	CartRepository cartRepository;

	@Mock
	PurchaseRepository purchaseRepository;

	@Mock
	PurchaseService purchaseService;

	@Mock
	LineItemService lineItemService;

	@Mock
	ModelMapper modelMapper;

	@InjectMocks
	CartService cartService;

	private static LineItem line(String code, float unitPrice, int quantity) {
		return LineItem.builder()
				.productCode(code)
				.unitPrice(unitPrice)
				.quantity(quantity)
				.build();
	}

	private PricingResult calculateTotalPrice(List<LineItem> items, boolean specialCart, boolean vip) {
		return ReflectionTestUtils.invokeMethod(
				cartService, "calculateTotalPrice", items, specialCart, vip);
	}

	@Test
	@DisplayName("Single line: subtotal is qty × unit; no volume discount when total quantity ≤ 3")
	void single_line_qty_times_unit_raw_and_no_volume_when_total_qty_at_most_three() {
		var items = List.of(line("SKU1", 150f, 2));
		var r = calculateTotalPrice(items, false, false);
		assertThat(r.getSubtotalRaw()).isEqualTo(300d);
		assertThat(r.getTotalAmount()).isEqualTo(300d);
	}

	@Test
	@DisplayName("Volume discount on a common cart when total quantity exceeds 3")
	void volume_discount_common_cart_when_total_quantity_exceeds_three() {
		var items = List.of(line("A", 200f, 4));
		var r = calculateTotalPrice(items, false, false);
		assertThat(r.getSubtotalRaw()).isEqualTo(800d);
		assertThat(r.getTotalAmount()).isEqualTo(500d);
	}

	@Test
	@DisplayName("Special cart applies the larger volume discount than a common cart")
	void volume_discount_special_cart_uses_higher_amount() {
		var items = List.of(line("A", 200f, 4));
		var r = calculateTotalPrice(items, true, false);
		assertThat(r.getTotalAmount()).isEqualTo(450d);
	}

	@Test
	@DisplayName("Volume discount uses the sum of quantities across all line items")
	void volume_uses_sum_of_quantities_across_lines() {
		var items = List.of(
				line("A", 100f, 2),
				line("B", 100f, 2));
		var r = calculateTotalPrice(items, false, false);
		assertThat(r.getSubtotalRaw()).isEqualTo(400d);
		assertThat(r.getTotalAmount()).isEqualTo(300d);
	}

	@Test
	@DisplayName("VIP discount applies when raw subtotal exceeds threshold (after volume rules)")
	void vip_discount_when_raw_exceeds_threshold_after_no_volume_discount_on_subtotal() {
		var items = List.of(
				line("1", 200f, 1),
				line("2", 200f, 1),
				line("3", 200f, 1),
				line("4", 200f, 1),
				line("5", 200f, 1),
				line("6", 200f, 1),
				line("7", 200f, 1),
				line("8", 200f, 1),
				line("9", 200f, 1),
				line("a", 200f, 1),
				line("b", 200f, 1));
		var r = calculateTotalPrice(items, false, true);
		assertThat(r.getSubtotalRaw()).isEqualTo(2200d);
		assertThat(r.getTotalAmount()).isEqualTo(1600d);
	}

	@Test
	@DisplayName("VIP discount is not applied when raw subtotal is exactly at the threshold")
	void vip_not_applied_when_raw_at_threshold() {
		var items = List.of(line("X", 2000f, 1));
		var r = calculateTotalPrice(items, false, true);
		assertThat(r.getSubtotalRaw()).isEqualTo(2000d);
		assertThat(r.getTotalAmount()).isEqualTo(2000d);
	}

	@Test
	@DisplayName("4×3 per line: qty 1 on each of four lines still pays for four units; volume applies on total quantity")
	void four_separate_lines_qty_one_same_sku_pay_full_units_then_volume() {
		var items = List.of(
				line("X", 100f, 1),
				line("X", 100f, 1),
				line("X", 100f, 1),
				line("X", 100f, 1));
		var r = calculateTotalPrice(items, false, false);
		assertThat(r.getSubtotalRaw()).isEqualTo(400d);
		assertThat(r.getTotalAmount()).isEqualTo(300d);
	}

	@Test
	@DisplayName("4×3 per line: quantity 8 pays for 6 units on that line")
	void four_for_three_on_single_line_quantity_eight() {
		var items = List.of(line("X", 100f, 8));
		var r = calculateTotalPrice(items, false, false);
		assertThat(r.getSubtotalRaw()).isEqualTo(800d);
		assertThat(r.getTotalAmount()).isEqualTo(500d);
	}

	@Test
	@DisplayName("4×3 per line: quantity 9 pays for 7 units (two free groups of four)")
	void four_for_three_on_single_line_quantity_nine() {
		var items = List.of(line("X", 100f, 9));
		var r = calculateTotalPrice(items, false, false);
		assertThat(r.getSubtotalRaw()).isEqualTo(900d);
		assertThat(r.getTotalAmount()).isEqualTo(600d);
	}

}

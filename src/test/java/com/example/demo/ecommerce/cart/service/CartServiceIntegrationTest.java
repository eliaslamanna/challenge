package com.example.demo.ecommerce.cart.service;

import com.example.demo.ecommerce.cart.dto.request.CartCreateRequest;
import com.example.demo.ecommerce.cart.dto.request.LineItemRequest;
import com.example.demo.ecommerce.cart.repository.CartRepository;
import com.example.demo.ecommerce.cart.repository.CartStatus;
import com.example.demo.ecommerce.exception.exceptions.BusinessRuleException;
import com.example.demo.ecommerce.exception.exceptions.NotFoundException;
import com.example.demo.ecommerce.purchase.repository.Purchase;
import com.example.demo.ecommerce.purchase.repository.PurchaseRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.data.Offset.offset;

@SpringBootTest
@Transactional
class CartServiceIntegrationTest {

	@Autowired
	CartService cartService;

	@Autowired
	CartRepository cartRepository;

	@Autowired
	PurchaseRepository purchaseRepository;

	@Test
	@DisplayName("finalizeCart throws when the cart has no line items")
	void finalizeCart_throws_when_cart_empty() {
		var cart = cartService.createCart(new CartCreateRequest("30123456", false));

		assertThatThrownBy(() -> cartService.finalizeCart(cart.getId()))
				.isInstanceOf(BusinessRuleException.class)
				.hasMessageContaining("empty");
	}

	@Test
	@DisplayName("finalizeCart throws when the cart id does not exist")
	void finalizeCart_throws_when_cart_not_found() {
		assertThatThrownBy(() -> cartService.finalizeCart("00000000-0000-0000-0000-000000000000"))
				.isInstanceOf(NotFoundException.class);
	}

	@Test
	@DisplayName("finalizeCart throws when the cart is not OPEN")
	void finalizeCart_throws_when_cart_not_open() {
		var cart = cartService.createCart(new CartCreateRequest("30123456", false));
		var entity = cartRepository.findById(cart.getId()).orElseThrow();
		entity.setStatus(CartStatus.CLOSED);
		cartRepository.save(entity);

		assertThatThrownBy(() -> cartService.finalizeCart(cart.getId()))
				.isInstanceOf(BusinessRuleException.class)
				.hasMessageContaining("not OPEN");
	}

	@Test
	@DisplayName("finalizeCart creates a purchase, closes the cart, and detaches line items from the cart")
	void finalizeCart_persists_purchase_closes_cart_and_links_line_items() {
		var cart = cartService.createCart(new CartCreateRequest("30123456", false));
		cartService.addItem(cart.getId(), new LineItemRequest("SKU-A", 2, 150f));

		var result = cartService.finalizeCart(cart.getId());

		assertThat(result.getPurchaseId()).isNotBlank();
		assertThat(result.getDni()).isEqualTo("30123456");
		assertThat(result.getSubtotalRaw()).isCloseTo(300d, offset(0.01));
		assertThat(result.getTotalAmount()).isCloseTo(300d, offset(0.01));
		assertThat(result.getItems()).hasSize(1);
		assertThat(result.getItems().getFirst().getProductCode()).isEqualTo("SKU-A");
		assertThat(result.getItems().getFirst().getQuantity()).isEqualTo(2);

		var purchase = purchaseRepository.findById(result.getPurchaseId()).orElseThrow();
		assertThat(purchase.getItems()).hasSize(1);
		assertThat(purchase.getItems().getFirst().getPurchase().getId()).isEqualTo(purchase.getId());
		assertThat(purchase.getItems().getFirst().getCart()).isNull();

		var cartAfter = cartRepository.findById(cart.getId()).orElseThrow();
		assertThat(cartAfter.getStatus()).isEqualTo(CartStatus.CLOSED);
		assertThat(cartAfter.getItems()).isEmpty();
	}

	@Test
	@DisplayName("finalizeCart applies volume discount when total quantity is greater than 3")
	void finalizeCart_applies_volume_discount_when_total_quantity_over_three() {
		var cart = cartService.createCart(new CartCreateRequest("30123456", false));
		cartService.addItem(cart.getId(), new LineItemRequest("SKU-A", 4, 200f));

		var result = cartService.finalizeCart(cart.getId());

		assertThat(result.getSubtotalRaw()).isCloseTo(800d, offset(0.01));
		assertThat(result.getTotalAmount()).isCloseTo(500d, offset(0.01));
	}

	@Test
	@DisplayName("Repeated addItem merges same SKU; 4×3 reduces billable qty then volume discount applies")
	void finalizeCart_repeated_adds_merge_same_product_then_volume_discount_applies() {
		var cart = cartService.createCart(new CartCreateRequest("30123456", false));
		for (int i = 0; i < 4; i++) {
			cartService.addItem(cart.getId(), new LineItemRequest("X", 1, 100f));
		}

		var result = cartService.finalizeCart(cart.getId());

		assertThat(result.getItems()).hasSize(1);
		assertThat(result.getItems().getFirst().getQuantity()).isEqualTo(4);
		assertThat(result.getSubtotalRaw()).isCloseTo(400d, offset(0.01));
		assertThat(result.getTotalAmount()).isCloseTo(200d, offset(0.01));
	}

	@Test
	@DisplayName("Special cart applies the higher volume discount on finalize")
	void finalizeCart_special_cart_applies_higher_volume_discount() {
		var cart = cartService.createCart(new CartCreateRequest("30123456", true));
		cartService.addItem(cart.getId(), new LineItemRequest("SKU-A", 4, 200f));

		var result = cartService.finalizeCart(cart.getId());

		assertThat(result.getTotalAmount()).isCloseTo(450d, offset(0.01));
	}

	@Test
	@DisplayName("finalizeCart applies VIP pricing when the customer's monthly purchase total exceeds the threshold")
	void finalizeCart_applies_vip_when_monthly_purchases_exceed_threshold() {
		var dni = "99911111";
		var month = YearMonth.now(ZoneOffset.UTC);
		savePurchase(dni, month, 3000f);
		savePurchase(dni, month, 2500f);

		var cart = cartService.createCart(new CartCreateRequest(dni, false));
		for (int i = 0; i < 11; i++) {
			cartService.addItem(cart.getId(), new LineItemRequest("P" + i, 1, 200f));
		}

		var result = cartService.finalizeCart(cart.getId());

		assertThat(result.getSubtotalRaw()).isCloseTo(2200d, offset(0.01));
		assertThat(result.getTotalAmount()).isCloseTo(1600d, offset(0.01));
	}

	@Test
	@DisplayName("deleteCart throws when the cart is not OPEN")
	void deleteCart_throws_when_cart_closed() {
		var cart = cartService.createCart(new CartCreateRequest("30123456", false));
		var entity = cartRepository.findById(cart.getId()).orElseThrow();
		entity.setStatus(CartStatus.CLOSED);
		cartRepository.save(entity);

		assertThatThrownBy(() -> cartService.deleteCart(cart.getId()))
				.isInstanceOf(BusinessRuleException.class)
				.hasMessageContaining("OPEN");
	}

	@Test
	@DisplayName("getCart throws when the cart id does not exist")
	void getCart_throws_when_missing() {
		assertThatThrownBy(() -> cartService.getCart("00000000-0000-0000-0000-000000000000"))
				.isInstanceOf(NotFoundException.class);
	}

	@Test
	@DisplayName("removeItem throws when the line item id is not part of the cart")
	void removeItem_throws_when_line_not_in_cart() {
		var cart = cartService.createCart(new CartCreateRequest("30123456", false));

		assertThatThrownBy(() -> cartService.removeItem(cart.getId(), "00000000-0000-0000-0000-000000000000"))
				.isInstanceOf(NotFoundException.class);
	}

	@Test
	@DisplayName("addItem merges quantity on the same line when the product code already exists")
	void addItem_merges_quantity_when_same_product_code() {
		var cart = cartService.createCart(new CartCreateRequest("30123456", false));
		cartService.addItem(cart.getId(), new LineItemRequest("SKU-X", 2, 150f));
		cartService.addItem(cart.getId(), new LineItemRequest("SKU-X", 3, 150f));

		var after = cartService.getCart(cart.getId());
		assertThat(after.getItems()).hasSize(1);
		assertThat(after.getItems().getFirst().getQuantity()).isEqualTo(5);
	}

	private void savePurchase(String dni, YearMonth month, float totalAmount) {
		var p = Purchase.builder()
				.dni(dni)
				.finalizedAt(month.atDay(5).atTime(12, 0).toInstant(ZoneOffset.UTC))
				.subtotalRaw(totalAmount)
				.totalAmount(totalAmount)
				.items(new ArrayList<>())
				.build();
		purchaseRepository.save(p);
	}

}

package com.example.demo.ecommerce.cart.service;

import com.example.demo.ecommerce.cart.dto.request.CartCreateRequest;
import com.example.demo.ecommerce.cart.dto.request.LineItemRequest;
import com.example.demo.ecommerce.lineItem.dto.LineItemResponse;
import com.example.demo.ecommerce.cart.dto.response.CartResponse;
import com.example.demo.ecommerce.cart.dto.response.FinalizeCartResponse;
import com.example.demo.ecommerce.cart.pricing.PricingResult;
import com.example.demo.ecommerce.cart.repository.Cart;
import com.example.demo.ecommerce.cart.repository.LineItem;
import com.example.demo.ecommerce.cart.repository.CartRepository;
import com.example.demo.ecommerce.exception.exceptions.BusinessRuleException;
import com.example.demo.ecommerce.exception.exceptions.NotFoundException;
import com.example.demo.ecommerce.lineItem.service.LineItemService;
import com.example.demo.ecommerce.purchase.repository.Purchase;
import com.example.demo.ecommerce.purchase.repository.PurchaseRepository;
import com.example.demo.ecommerce.purchase.service.PurchaseService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static com.example.demo.ecommerce.cart.repository.CartStatus.CLOSED;
import static com.example.demo.ecommerce.cart.repository.CartStatus.OPEN;
import static java.time.Instant.now;

@Service
@AllArgsConstructor
@Slf4j
public class CartService {

	private static final double COMMON_CART_VOLUME_DISCOUNT = 100d;

	private static final double SPECIAL_CART_VOLUME_DISCOUNT = 150d;

	private static final float VIP_THRESHOLD = 2000f;

	private static final float VIP_DISCOUNT = 500f;

	private final CartRepository cartRepository;

	private final PurchaseRepository purchaseRepository;

	private final PurchaseService purchaseService;

	private final LineItemService lineItemService;

	private final ModelMapper modelMapper;

	@Transactional
	public CartResponse createCart(CartCreateRequest request) {
		var cart = modelMapper.map(request, Cart.class);
		cart = cartRepository.save(cart);

		log.info("Cart created: {}", cart);
		return toResponse(cart);
	}

	@Transactional
	public void deleteCart(String cartId) {
		var cart = cartRepository.findById(cartId)
				.orElseThrow(() -> new NotFoundException("Cart not found: " + cartId));

		if (!OPEN.equals(cart.getStatus())) {
			throw new BusinessRuleException("Only OPEN carts can be deleted");
		}

		cartRepository.delete(cart);
		log.info("Cart deleted: {}", cart);
	}

	@Transactional
	public CartResponse addItem(String cartId, LineItemRequest request) {
		var cart = this.getOpenCart(cartId);

		var lineItem = cart.cartContainsItem(request.getProductCode()) ? LineItem.builder()
					.cart(cart)
					.productCode(request.getProductCode())
					.quantity(request.getQuantity())
					.unitPrice(request.getUnitPrice())
					.build() :
				lineItemService.save(LineItem.builder()
					.cart(cart)
					.productCode(request.getProductCode())
					.quantity(request.getQuantity())
					.unitPrice(request.getUnitPrice())
					.build());

		cart.addItem(lineItem);
		cartRepository.save(cart);

		log.info("Added lineItem {} to cart {}", lineItem.getProductCode(), cart.getId());
		return toResponse(cartRepository.findById(cartId).orElseThrow());
	}

	@Transactional
	public CartResponse removeItem(String cartId, String itemId) {
		var cart = this.getOpenCart(cartId);

		var lineItem = cart.getItems().stream()
				.filter(i -> i.getId() != null && i.getId().equals(itemId))
				.findFirst()
				.orElseThrow(() -> new NotFoundException("Item not found in cart"));

		cart.removeItem(lineItem);
		cartRepository.save(cart);
		lineItemService.delete(lineItem);

		log.info("Removed lineItem {} from cart {}", lineItem.getProductCode(), cart.getId());
		return toResponse(cartRepository.findById(cartId).orElseThrow());
	}

	@Transactional(readOnly = true)
	public CartResponse getCart(String cartId) {
		var cart = cartRepository.findById(cartId)
				.orElseThrow(() -> new NotFoundException("Cart not found: " + cartId));
		return toResponse(cart);
	}

	@Transactional
	public FinalizeCartResponse finalizeCart(String cartId) {
		var cart = this.getOpenCart(cartId);

		if (cart.getItems().isEmpty()) {
			throw new BusinessRuleException("Cart is empty");
		}

		var finalizedAt = now();
		var isVipClient = purchaseService.isVipClient(cart.getDni(), finalizedAt);

		var calculatedTotalPrice = this.calculateTotalPrice(cart.getItems(), cart.isSpecial(), isVipClient);

		var purchase = Purchase.builder()
				.dni(cart.getDni())
				.finalizedAt(finalizedAt)
				.subtotalRaw(calculatedTotalPrice.getSubtotalRaw())
				.totalAmount(calculatedTotalPrice.getTotalAmount())
				.build();

		for (var lineItem : new ArrayList<>(cart.getItems())) {
			lineItem.setPurchase(purchase);
			purchase.getItems().add(lineItem);
			lineItem.setCart(null);
			cart.removeItem(lineItem);
		}

		purchaseRepository.save(purchase);

		cart.setStatus(CLOSED);
		cartRepository.save(cart);
		log.info("Cart {} finalized into purchase {}", cart.getId(), purchase.getId());

		return FinalizeCartResponse.builder()
				.purchaseId(purchase.getId())
				.dni(purchase.getDni())
				.finalizedAt(purchase.getFinalizedAt())
				.subtotalRaw(purchase.getSubtotalRaw())
				.totalAmount(purchase.getTotalAmount())
				.items(purchase.getItems().stream()
						.map(li -> modelMapper.map(li, LineItemResponse.class))
						.toList())
				.build();
	}

	private Cart getOpenCart(String cartId) {
		var cart = cartRepository.findById(cartId)
				.orElseThrow(() -> new NotFoundException("Cart not found: " + cartId));

		if (!OPEN.equals(cart.getStatus())) {
			throw new BusinessRuleException("Cart is not OPEN");
		}

		return cart;
	}

	private CartResponse toResponse(Cart cart) {
		var items = cart.getItems().stream()
				.map(i -> modelMapper.map(i, LineItemResponse.class))
				.toList();

		return CartResponse.builder()
				.id(cart.getId())
				.dni(cart.getDni())
				.special(cart.isSpecial())
				.createdAt(cart.getCreatedAt())
				.status(cart.getStatus())
				.items(items)
				.build();
	}

	private double apply4x3Sale(List<LineItem> items) {
		return items.stream()
				.mapToDouble(item -> this.takeOutSaleItems(item) * (double) item.getUnitPrice())
				.sum();
	}

	private int takeOutSaleItems(LineItem item) {
		int quantity = item.getQuantity();
		return quantity - (quantity / 4);
	}

	private double calculateVolumeDiscount(int lineCount, boolean specialCart) {
		if (lineCount <= 3) {
			return 0d;
		}

		return specialCart ? SPECIAL_CART_VOLUME_DISCOUNT : COMMON_CART_VOLUME_DISCOUNT;
	}

	private double calculateVipDiscount(boolean isVipClient, double totalRawPrice) {
		if (!isVipClient || totalRawPrice <= VIP_THRESHOLD) {
			return 0d;
		}

		return VIP_DISCOUNT;
	}

	private PricingResult calculateTotalPrice(List<LineItem> items, boolean isSpecialCart, boolean isVipClient) {
		var totalRawPrice = items.stream().mapToDouble(LineItem::getTotalPrice).sum();
		var totalItemsQuantity = items.stream().mapToInt(LineItem::getQuantity).sum();

		var volumeDiscount = this.calculateVolumeDiscount(totalItemsQuantity, isSpecialCart);
		var vipDiscount = this.calculateVipDiscount(isVipClient, totalRawPrice);

		var totalWithoutDiscounts = this.apply4x3Sale(items);
		var totalPrice = totalWithoutDiscounts - volumeDiscount - vipDiscount;

		return PricingResult.builder()
				.subtotalRaw(totalRawPrice)
				.totalAmount(totalPrice)
				.build();
	}

}

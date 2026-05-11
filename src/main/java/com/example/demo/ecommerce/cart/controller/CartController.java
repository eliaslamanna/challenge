package com.example.demo.ecommerce.cart.controller;

import com.example.demo.ecommerce.cart.dto.request.CartCreateRequest;
import com.example.demo.ecommerce.cart.dto.request.LineItemRequest;
import com.example.demo.ecommerce.cart.dto.response.CartResponse;
import com.example.demo.ecommerce.cart.dto.response.FinalizeCartResponse;
import com.example.demo.ecommerce.cart.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.ResponseEntity.noContent;
import static org.springframework.http.ResponseEntity.ok;
import static org.springframework.http.ResponseEntity.status;

@RestController
@RequestMapping(value = "/carts", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Shopping cart", description = "Create carts, manage items, and checkout")
@RequiredArgsConstructor
public class CartController {

	private final CartService cartService;

	@PostMapping(consumes = APPLICATION_JSON_VALUE)
	@Operation(summary = "Create a shopping cart (standard or special)")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "201", description = "Cart created."),
			@ApiResponse(responseCode = "400", description = "Bad request."),
			@ApiResponse(responseCode = "500", description = "Internal server error.")})
	public ResponseEntity<CartResponse> create(@Valid @RequestBody CartCreateRequest request) {
		return status(CREATED).body(cartService.createCart(request));
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Delete an open cart")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "204", description = "Cart deleted."),
			@ApiResponse(responseCode = "400", description = "Bad request."),
			@ApiResponse(responseCode = "500", description = "Internal server error.")})
	public ResponseEntity<Void> delete(@PathVariable String id) {
		cartService.deleteCart(id);
		return noContent().build();
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get cart state - total units and items")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Cart state."),
			@ApiResponse(responseCode = "400", description = "Bad request."),
			@ApiResponse(responseCode = "500", description = "Internal server error.")})
	public ResponseEntity<CartResponse> get(@PathVariable String id) {
		return ok(cartService.getCart(id));
	}

	@PostMapping(value = "/{id}/items", consumes = APPLICATION_JSON_VALUE)
	@Operation(summary = "Add an item to the cart")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Item added to the cart."),
			@ApiResponse(responseCode = "400", description = "Bad request."),
			@ApiResponse(responseCode = "500", description = "Internal server error.")})
	public ResponseEntity<CartResponse> addItem(
			@PathVariable String id, @Valid @RequestBody LineItemRequest request) {
		return ok(cartService.addItem(id, request));
	}

	@DeleteMapping("/{id}/items/{itemId}")
	@Operation(summary = "Remove an item from the cart")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Item removed from the cart."),
			@ApiResponse(responseCode = "400", description = "Bad request."),
			@ApiResponse(responseCode = "500", description = "Internal server error.")})
	public ResponseEntity<CartResponse> removeItem(@PathVariable String id, @PathVariable String itemId) {
		return ok(cartService.removeItem(id, itemId));
	}

	@PostMapping("/{id}/finalize")
	@Operation(summary = "Checkout: apply promotions and record the purchase")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Checkout completed."),
			@ApiResponse(responseCode = "400", description = "Bad request."),
			@ApiResponse(responseCode = "500", description = "Internal server error.")})
	public ResponseEntity<FinalizeCartResponse> finalize(@PathVariable String id) {
		return ok(cartService.finalizeCart(id));
	}

}

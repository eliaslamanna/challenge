package com.example.demo.ecommerce.purchase.controller;

import com.example.demo.ecommerce.purchase.dto.request.PurchaseSearchRequest;
import com.example.demo.ecommerce.purchase.dto.response.PurchaseResponse;
import com.example.demo.ecommerce.purchase.service.PurchaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.SortDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.data.domain.Sort.Direction.DESC;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.ResponseEntity.ok;

@RestController
@RequestMapping(value = "/purchases", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Purchases", description = "Completed purchase history by customer DNI")
@RequiredArgsConstructor
public class PurchaseController {

	private final PurchaseService purchaseService;

	@GetMapping
	@Operation(summary = "List purchases for a customer")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "List of purchases."),
			@ApiResponse(responseCode = "400", description = "Bad request."),
			@ApiResponse(responseCode = "500", description = "Internal server error.")})
	public ResponseEntity<Page<PurchaseResponse>> list(@Valid PurchaseSearchRequest request, @SortDefault(sort = {"finalizedAt"}, direction = DESC) Pageable pageable) {
		return ok(purchaseService.listPurchases(request, pageable));
	}

}

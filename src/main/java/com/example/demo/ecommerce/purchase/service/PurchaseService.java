package com.example.demo.ecommerce.purchase.service;

import com.example.demo.ecommerce.purchase.dto.request.PurchaseSearchRequest;
import com.example.demo.ecommerce.purchase.dto.response.PurchaseResponse;
import com.example.demo.ecommerce.lineItem.dto.LineItemResponse;
import com.example.demo.ecommerce.purchase.repository.Purchase;
import com.example.demo.ecommerce.purchase.repository.PurchaseRepository;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.time.Instant;
import java.time.ZonedDateTime;

import static java.time.LocalTime.MAX;
import static java.time.ZoneOffset.UTC;
import static org.springframework.data.domain.Pageable.unpaged;

@Service
public class PurchaseService {

	private static final float VIP_MONTHLY_THRESHOLD = 5000f;

	private final PurchaseRepository purchaseRepository;

	private final ModelMapper modelMapper;

	public PurchaseService(PurchaseRepository purchaseRepository, ModelMapper modelMapper) {
		this.purchaseRepository = purchaseRepository;
		this.modelMapper = modelMapper;
	}

	@Transactional(readOnly = true)
	public Page<PurchaseResponse> listPurchases(PurchaseSearchRequest request, Pageable pageable) {
		return purchaseRepository
				.search(request.getDni(), request.getFrom(), request.getTo(), pageable)
				.map(this::toDetail);
	}

	@Transactional(readOnly = true)
	public boolean isVipClient(String dni, Instant finalizedAt) {
		var currentMonth = YearMonth.from(ZonedDateTime.ofInstant(finalizedAt, UTC));
		var request = PurchaseSearchRequest.builder()
				.dni(dni)
				.from(currentMonth.atDay(1).atStartOfDay().toInstant(UTC))
				.to(currentMonth.atEndOfMonth().atTime(MAX).toInstant(UTC))
				.build();

		var purchases = this.listPurchases(request, unpaged());
		return purchases.getContent().stream()
				.mapToDouble(PurchaseResponse::getTotalAmount)
				.sum() > VIP_MONTHLY_THRESHOLD;
	}

	private PurchaseResponse toDetail(Purchase p) {
		return PurchaseResponse.builder()
				.purchaseId(p.getId())
				.dni(p.getDni())
				.finalizedAt(p.getFinalizedAt())
				.subtotalRaw((float) p.getSubtotalRaw())
				.totalAmount((float) p.getTotalAmount())
				.items(p.getItems().stream().map(li -> modelMapper.map(li, LineItemResponse.class)).toList())
				.build();
	}

}

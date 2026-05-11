package com.example.demo.ecommerce.purchase.service;

import com.example.demo.ecommerce.purchase.repository.Purchase;
import com.example.demo.ecommerce.purchase.repository.PurchaseRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class PurchaseServiceVipIntegrationTest {

	@Autowired
	PurchaseRepository purchaseRepository;

	@Autowired
	PurchaseService purchaseService;

	@Test
	@DisplayName("isVipClient uses the current calendar month; true for DNI with enough monthly spend, false otherwise")
	void isVip_uses_current_calendar_month_via_same_query_as_listing() {
		var dni = "30123456";
		var current = YearMonth.now(ZoneOffset.UTC);

		sumSave(dni, current, 3000f);
		sumSave(dni, current, 2500f);

		var checkout = Instant.now();

		assertThat(purchaseService.isVipClient(dni, checkout)).isTrue();
		assertThat(purchaseService.isVipClient("88888888", checkout)).isFalse();
	}

	private void sumSave(String dni, YearMonth month, float total) {
		var p = Purchase.builder()
				.dni(dni)
				.finalizedAt(month.atDay(5).atTime(12, 0).toInstant(ZoneOffset.UTC))
				.subtotalRaw(total)
				.totalAmount(total)
				.items(List.of())
				.build();
		purchaseRepository.save(p);
	}

}

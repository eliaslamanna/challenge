package com.example.demo.ecommerce.purchase.service;

import com.example.demo.ecommerce.purchase.dto.request.PurchaseSearchRequest;
import com.example.demo.ecommerce.purchase.repository.Purchase;
import com.example.demo.ecommerce.purchase.repository.PurchaseRepository;
import org.modelmapper.ModelMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("PurchaseService (mocked repository)")
class PurchaseServiceMockTest {

	@Mock
	PurchaseRepository purchaseRepository;

	@Mock
	ModelMapper modelMapper;

	@InjectMocks
	PurchaseService purchaseService;

	@Test
	@DisplayName("listPurchases with unpaged passes null from/to to the repository search")
	void listPurchases_withUnpaged_passesNullRangeToSearch() {
		when(purchaseRepository.search(eq("30123456"), eq(null), eq(null), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of()));

		var search = PurchaseSearchRequest.builder()
				.dni("30123456")
				.build();

		purchaseService.listPurchases(search, Pageable.unpaged());

		var pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
		verify(purchaseRepository).search(eq("30123456"), eq(null), eq(null), pageableCaptor.capture());
		assertThat(pageableCaptor.getValue()).isEqualTo(Pageable.unpaged());
	}

	@Test
	@DisplayName("listPurchases passes the exact from/to instants from the search request to the repository")
	void listPurchases_withUnpaged_passesInclusiveDateBoundariesAtDayEdges() {
		when(purchaseRepository.search(eq("30123456"), any(), any(), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of()));

		var search = PurchaseSearchRequest.builder()
				.dni("30123456")
				.from(Instant.parse("2026-01-10T00:00:00Z"))
				.to(Instant.parse("2026-01-20T23:59:59.999999999Z"))
				.build();

		purchaseService.listPurchases(search, Pageable.unpaged());

		var fromCaptor = ArgumentCaptor.forClass(Instant.class);
		var toCaptor = ArgumentCaptor.forClass(Instant.class);
		var pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
		verify(purchaseRepository).search(eq("30123456"), fromCaptor.capture(), toCaptor.capture(), pageableCaptor.capture());
		assertThat(fromCaptor.getValue()).isEqualTo(Instant.parse("2026-01-10T00:00:00Z"));
		assertThat(toCaptor.getValue()).isEqualTo(Instant.parse("2026-01-20T23:59:59.999999999Z"));
		assertThat(pageableCaptor.getValue()).isEqualTo(Pageable.unpaged());
	}

	@Test
	@DisplayName("isVipClient queries purchases for the checkout month and returns true when totals exceed the VIP threshold")
	void isVipClient_queriesCurrentCalendarMonthTotalsViaListing() {
		var checkout = YearMonth.of(2026, 6).atDay(15).atTime(14, 30).toInstant(ZoneOffset.UTC);
		var expectedMonth = YearMonth.of(2026, 6);

		when(purchaseRepository.search(
				eq("88888888"),
				eq(expectedMonth.atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC)),
				eq(expectedMonth.atEndOfMonth().atTime(23, 59, 59, 999_999_999).toInstant(ZoneOffset.UTC)),
				any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(
						dummyPurchase("10000000-0000-4000-8000-000000000001", "88888888", expectedMonth, 3000f),
						dummyPurchase("10000000-0000-4000-8000-000000000002", "88888888", expectedMonth, 2500f))));

		assertThat(purchaseService.isVipClient("88888888", checkout)).isTrue();

		var pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
		verify(purchaseRepository).search(
				eq("88888888"),
				eq(expectedMonth.atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC)),
				eq(expectedMonth.atEndOfMonth().atTime(23, 59, 59, 999_999_999).toInstant(ZoneOffset.UTC)),
				pageableCaptor.capture());
		assertThat(pageableCaptor.getValue()).isEqualTo(Pageable.unpaged());
	}

	private static Purchase dummyPurchase(String id, String dni, YearMonth month, float totalAmount) {
		return Purchase.builder()
				.id(id)
				.dni(dni)
				.finalizedAt(month.atDay(3).atStartOfDay().toInstant(ZoneOffset.UTC))
				.subtotalRaw(totalAmount)
				.totalAmount(totalAmount)
				.items(new ArrayList<>())
				.build();
	}

}

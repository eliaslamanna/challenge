package com.example.demo.ecommerce.purchase.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface PurchaseRepository extends JpaRepository<Purchase, String> {

	@Query("""
			SELECT p
			FROM Purchase p
			WHERE p.dni = :dni
			  AND (:from IS NULL OR p.finalizedAt >= :from)
			  AND (:to IS NULL OR p.finalizedAt <= :to)
			""")
	Page<Purchase> search(
			@Param("dni") String dni,
			@Param("from") Instant from,
			@Param("to") Instant to,
			Pageable pageable);
}

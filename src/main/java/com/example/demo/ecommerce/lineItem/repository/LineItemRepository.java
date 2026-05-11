package com.example.demo.ecommerce.lineItem.repository;

import com.example.demo.ecommerce.cart.repository.LineItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LineItemRepository extends JpaRepository<LineItem, String> {
}

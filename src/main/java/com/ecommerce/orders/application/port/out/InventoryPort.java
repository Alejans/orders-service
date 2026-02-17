package com.ecommerce.orders.application.port.out;

import java.util.Optional;

import com.ecommerce.orders.domain.model.Product;

public interface InventoryPort {
	boolean reserveInventory(Long productId, int quantity);

	boolean releaseInventory(Long productId, int quantity);

	Optional<Product> getProduct(Long productId);

	int getAvailableStock(Long productId);
}
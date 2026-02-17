package com.ecommerce.orders.infrastructure.adapter.out.persistence;

import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.orders.application.port.out.InventoryPort;
import com.ecommerce.orders.domain.model.Product;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.entity.ProductEntity;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.mapper.ProductMapper;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.repository.ProductJpaRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class InventoryPersistenceAdapter implements InventoryPort {

	private final ProductJpaRepository productRepository;
	private final ProductMapper productMapper;

	@Override
	@Transactional
	public boolean reserveInventory(Long productId, int quantity) {
		Optional<ProductEntity> productOpt = productRepository.findById(productId);

		if (productOpt.isPresent()) {
			ProductEntity product = productOpt.get();

			if (product.getAvailableQuantity() >= quantity) {
				product.setAvailableQuantity(product.getAvailableQuantity() - quantity);
				productRepository.save(product);
				return true;
			}
		}

		return false;
	}

	@Override
	@Transactional
	public boolean releaseInventory(Long productId, int quantity) {
		Optional<ProductEntity> productOpt = productRepository.findById(productId);

		if (productOpt.isPresent()) {
			ProductEntity product = productOpt.get();
			product.setAvailableQuantity(product.getAvailableQuantity() + quantity);
			productRepository.save(product);
			return true;
		}

		return false;
	}

	@Override
	public Optional<Product> getProduct(Long productId) {
		return productRepository.findById(productId).map(productMapper::toDomain);
	}

	@Override
	public int getAvailableStock(Long productId) {
		return productRepository.findById(productId).map(ProductEntity::getAvailableQuantity).orElse(0);
	}
}
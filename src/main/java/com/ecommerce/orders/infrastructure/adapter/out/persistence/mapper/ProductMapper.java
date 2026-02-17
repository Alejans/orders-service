package com.ecommerce.orders.infrastructure.adapter.out.persistence.mapper;

import org.springframework.stereotype.Component;

import com.ecommerce.orders.domain.model.Product;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.entity.ProductEntity;

@Component
public class ProductMapper {

	public Product toDomain(ProductEntity entity) {
		if (entity == null) {
			return null;
		}

		return Product.builder().id(entity.getId()).name(entity.getName()).description(entity.getDescription())
				.price(entity.getPrice()).availableQuantity(entity.getAvailableQuantity()).version(entity.getVersion())
				.build();
	}

	public ProductEntity toEntity(Product domain) {
		if (domain == null) {
			return null;
		}

		return ProductEntity.builder().id(domain.getId()).name(domain.getName()).description(domain.getDescription())
				.price(domain.getPrice()).availableQuantity(domain.getAvailableQuantity()).version(domain.getVersion())
				.build();
	}
}

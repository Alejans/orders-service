package com.ecommerce.orders.infrastructure.adapter.out.persistence.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ecommerce.orders.domain.model.Product;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.entity.ProductEntity;

class ProductMapperTest {

	private ProductMapper productMapper;
	private Product productDomain;
	private ProductEntity productEntity;

	@BeforeEach
	void setUp() {
		productMapper = new ProductMapper();

		productDomain = Product.builder().id(1L).name("Test Product").description("Test Description")
				.price(new BigDecimal("19.99")).availableQuantity(10).version(0L).build();

		productEntity = ProductEntity.builder().id(1L).name("Test Product").description("Test Description")
				.price(new BigDecimal("19.99")).availableQuantity(10).version(0L).build();
	}

	@Test
	void toDomain_ShouldMapEntityToDomain() {
		// Act
		Product result = productMapper.toDomain(productEntity);

		// Assert
		assertNotNull(result);
		assertEquals(productEntity.getId(), result.getId());
		assertEquals(productEntity.getName(), result.getName());
		assertEquals(productEntity.getDescription(), result.getDescription());
		assertEquals(productEntity.getPrice(), result.getPrice());
		assertEquals(productEntity.getAvailableQuantity(), result.getAvailableQuantity());
		assertEquals(productEntity.getVersion(), result.getVersion());
	}

	@Test
	void toDomain_ShouldReturnNull_WhenEntityIsNull() {
		// Act
		Product result = productMapper.toDomain(null);

		// Assert
		assertNull(result);
	}

	@Test
	void toEntity_ShouldMapDomainToEntity() {
		// Act
		ProductEntity result = productMapper.toEntity(productDomain);

		// Assert
		assertNotNull(result);
		assertEquals(productDomain.getId(), result.getId());
		assertEquals(productDomain.getName(), result.getName());
		assertEquals(productDomain.getDescription(), result.getDescription());
		assertEquals(productDomain.getPrice(), result.getPrice());
		assertEquals(productDomain.getAvailableQuantity(), result.getAvailableQuantity());
		assertEquals(productDomain.getVersion(), result.getVersion());
	}

	@Test
	void toEntity_ShouldReturnNull_WhenDomainIsNull() {
		// Act
		ProductEntity result = productMapper.toEntity(null);

		// Assert
		assertNull(result);
	}
}
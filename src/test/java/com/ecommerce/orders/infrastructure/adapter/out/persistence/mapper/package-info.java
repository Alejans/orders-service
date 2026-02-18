package com.ecommerce.orders.infrastructure.adapter.out.persistence.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ecommerce.orders.domain.model.Order;
import com.ecommerce.orders.domain.model.OrderItem;
import com.ecommerce.orders.domain.model.OrderStatus;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.entity.OrderEntity;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.entity.OrderItemEntity;

class OrderMapperTest {

	private OrderMapper orderMapper;
	private Order orderDomain;
	private OrderEntity orderEntity;
	private LocalDateTime now;

	@BeforeEach
	void setUp() {
		orderMapper = new OrderMapper();
		now = LocalDateTime.now();

		// Setup domain order
		OrderItem item = OrderItem.builder().id(1L).productId(1L).productName("Test Product").quantity(2)
				.unitPrice(new BigDecimal("19.99")).build();

		orderDomain = Order.builder().id(1L).orderNumber("ORD-12345").userId(1L).status(OrderStatus.CREATED)
				.totalAmount(new BigDecimal("39.98")).shippingAddress("123 Test St").createdAt(now).updatedAt(now)
				.items(Arrays.asList(item)).version(0L).build();

		// Setup entity order
		OrderItemEntity itemEntity = OrderItemEntity.builder().id(1L).productId(1L).productName("Test Product")
				.quantity(2).unitPrice(new BigDecimal("19.99")).build();

		orderEntity = OrderEntity.builder().id(1L).orderNumber("ORD-12345").userId(1L).status(OrderStatus.CREATED)
				.totalAmount(new BigDecimal("39.98")).shippingAddress("123 Test St").createdAt(now).updatedAt(now)
				.version(0L).build();

		itemEntity.setOrder(orderEntity);
		orderEntity.setItems(Arrays.asList(itemEntity));
	}

	@Test
	void toDomain_ShouldMapEntityToDomain() {
		// Act
		Order result = orderMapper.toDomain(orderEntity);

		// Assert
		assertNotNull(result);
		assertEquals(orderEntity.getId(), result.getId());
		assertEquals(orderEntity.getOrderNumber(), result.getOrderNumber());
		assertEquals(orderEntity.getUserId(), result.getUserId());
		assertEquals(orderEntity.getStatus(), result.getStatus());
		assertEquals(orderEntity.getTotalAmount(), result.getTotalAmount());
		assertEquals(orderEntity.getShippingAddress(), result.getShippingAddress());
		assertEquals(orderEntity.getCreatedAt(), result.getCreatedAt());
		assertEquals(orderEntity.getUpdatedAt(), result.getUpdatedAt());
		assertEquals(orderEntity.getVersion(), result.getVersion());

		// Check items
		assertFalse(result.getItems().isEmpty());
		assertEquals(1, result.getItems().size());
		assertEquals(orderEntity.getItems().get(0).getId(), result.getItems().get(0).getId());
		assertEquals(orderEntity.getItems().get(0).getProductId(), result.getItems().get(0).getProductId());
		assertEquals(orderEntity.getItems().get(0).getProductName(), result.getItems().get(0).getProductName());
		assertEquals(orderEntity.getItems().get(0).getQuantity(), result.getItems().get(0).getQuantity());
		assertEquals(orderEntity.getItems().get(0).getUnitPrice(), result.getItems().get(0).getUnitPrice());
	}

	@Test
	void toDomain_ShouldReturnNull_WhenEntityIsNull() {
		// Act
		Order result = orderMapper.toDomain(null);

		// Assert
		assertNull(result);
	}

	@Test
	void toEntity_ShouldMapDomainToEntity() {
		// Act
		OrderEntity result = orderMapper.toEntity(orderDomain);

		// Assert
		assertNotNull(result);
		assertEquals(orderDomain.getId(), result.getId());
		assertEquals(orderDomain.getOrderNumber(), result.getOrderNumber());
		assertEquals(orderDomain.getUserId(), result.getUserId());
		assertEquals(orderDomain.getStatus(), result.getStatus());
		assertEquals(orderDomain.getTotalAmount(), result.getTotalAmount());
		assertEquals(orderDomain.getShippingAddress(), result.getShippingAddress());
		assertEquals(orderDomain.getCreatedAt(), result.getCreatedAt());
		assertEquals(orderDomain.getUpdatedAt(), result.getUpdatedAt());
		assertEquals(orderDomain.getVersion(), result.getVersion());

		// Check items
		assertFalse(result.getItems().isEmpty());
		assertEquals(1, result.getItems().size());
		assertEquals(orderDomain.getItems().get(0).getId(), result.getItems().get(0).getId());
		assertEquals(orderDomain.getItems().get(0).getProductId(), result.getItems().get(0).getProductId());
		assertEquals(orderDomain.getItems().get(0).getProductName(), result.getItems().get(0).getProductName());
		assertEquals(orderDomain.getItems().get(0).getQuantity(), result.getItems().get(0).getQuantity());
		assertEquals(orderDomain.getItems().get(0).getUnitPrice(), result.getItems().get(0).getUnitPrice());
	}

	@Test
	void toEntity_ShouldReturnNull_WhenDomainIsNull() {
		// Act
		OrderEntity result = orderMapper.toEntity(null);

		// Assert
		assertNull(result);
	}
}
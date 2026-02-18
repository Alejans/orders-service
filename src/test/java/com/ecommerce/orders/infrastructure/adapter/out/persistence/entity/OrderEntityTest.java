package com.ecommerce.orders.infrastructure.adapter.out.persistence.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import com.ecommerce.orders.domain.model.OrderStatus;

class OrderEntityTest {

	@Test
	void builder_ShouldCreateOrderEntity() {
		// Act
		OrderEntity order = OrderEntity.builder().id(1L).orderNumber("ORD-12345").userId(1L).status(OrderStatus.CREATED)
				.totalAmount(new BigDecimal("99.99")).shippingAddress("123 Test St").createdAt(LocalDateTime.now())
				.updatedAt(LocalDateTime.now()).items(new ArrayList<>()).version(0L).build();

		// Assert
		assertNotNull(order);
		assertEquals(1L, order.getId());
		assertEquals("ORD-12345", order.getOrderNumber());
		assertEquals(OrderStatus.CREATED, order.getStatus());
		assertEquals(new BigDecimal("99.99"), order.getTotalAmount());
	}

	@Test
	void addItem_ShouldAddItemAndSetOrderReference() {
		// Arrange
		OrderEntity order = new OrderEntity();
		OrderItemEntity item = new OrderItemEntity();

		// Act
		order.addItem(item);

		// Assert
		assertEquals(1, order.getItems().size());
		assertSame(item, order.getItems().get(0));
		assertSame(order, item.getOrder());
	}

	@Test
	void gettersAndSetters_ShouldWorkProperly() {
		// Arrange
		OrderEntity order = new OrderEntity();
		LocalDateTime now = LocalDateTime.now();

		// Act
		order.setId(1L);
		order.setOrderNumber("ORD-12345");
		order.setUserId(1L);
		order.setStatus(OrderStatus.CREATED);
		order.setTotalAmount(new BigDecimal("99.99"));
		order.setShippingAddress("123 Test St");
		order.setCreatedAt(now);
		order.setUpdatedAt(now);
		order.setVersion(0L);

		// Assert
		assertEquals(1L, order.getId());
		assertEquals("ORD-12345", order.getOrderNumber());
		assertEquals(1L, order.getUserId());
		assertEquals(OrderStatus.CREATED, order.getStatus());
		assertEquals(new BigDecimal("99.99"), order.getTotalAmount());
		assertEquals("123 Test St", order.getShippingAddress());
		assertEquals(now, order.getCreatedAt());
		assertEquals(now, order.getUpdatedAt());
		assertEquals(0L, order.getVersion());
	}
}
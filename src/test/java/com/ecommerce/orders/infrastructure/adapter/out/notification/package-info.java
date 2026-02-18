package com.ecommerce.orders.infrastructure.adapter.out.notification;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecommerce.orders.domain.event.OrderCreatedEvent;
import com.ecommerce.orders.domain.event.OrderStatusChangedEvent;
import com.ecommerce.orders.domain.model.Order;
import com.ecommerce.orders.domain.model.OrderStatus;

@ExtendWith(MockitoExtension.class)
class OrderEventListenerTest {

	@InjectMocks
	private OrderEventListener listener;

	@Test
	void handleOrderCreatedEvent_ShouldProcessEvent() {
		// Arrange
		Order order = Order.builder().id(1L).orderNumber("ORD-12345").build();

		OrderCreatedEvent event = new OrderCreatedEvent(order);

		// Act
		listener.handleOrderCreatedEvent(event);

		// No assert needed as we're just verifying the method doesn't throw an
		// exception
		// In a real scenario, you might verify that notifications were sent
	}

	@Test
	void handleOrderStatusChangedEvent_ShouldProcessEvent() {
		// Arrange
		Order order = Order.builder().id(1L).orderNumber("ORD-12345").status(OrderStatus.PAYMENT_PENDING).build();

		OrderStatusChangedEvent event = new OrderStatusChangedEvent(order, OrderStatus.CREATED,
				OrderStatus.PAYMENT_PENDING);

		// Act
		listener.handleOrderStatusChangedEvent(event);

		// No assert needed as we're just verifying the method doesn't throw an
		// exception
		// In a real scenario, you might verify that notifications were sent
	}
}
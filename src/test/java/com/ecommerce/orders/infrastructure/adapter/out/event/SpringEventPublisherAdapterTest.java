package com.ecommerce.orders.infrastructure.adapter.out.event;

import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import com.ecommerce.orders.domain.event.OrderCreatedEvent;
import com.ecommerce.orders.domain.model.Order;

@ExtendWith(MockitoExtension.class)
class SpringEventPublisherAdapterTest {

	@Mock
	private ApplicationEventPublisher applicationEventPublisher;

	@InjectMocks
	private SpringEventPublisherAdapter adapter;

	@Test
	void publish_ShouldDelegateToApplicationEventPublisher() {
		// Arrange
		Order order = Order.builder().id(1L).build();
		OrderCreatedEvent event = new OrderCreatedEvent(order);

		// Act
		adapter.publish(event);

		// Assert
		verify(applicationEventPublisher).publishEvent(event);
	}
}
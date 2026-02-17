package com.ecommerce.orders.infrastructure.adapter.out.notification;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.ecommerce.orders.domain.event.OrderCreatedEvent;
import com.ecommerce.orders.domain.event.OrderStatusChangedEvent;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class OrderEventListener {

	@Async
	@EventListener
	public void handleOrderCreatedEvent(OrderCreatedEvent event) {
		log.info("Order created event received: {}", event.getOrder().getOrderNumber());
		// Aquí se implementaría la lógica para enviar notificaciones (email, SMS, etc.)
		// También se podría publicar en un sistema de mensajería como Kafka o RabbitMQ
	}

	@Async
	@EventListener
	public void handleOrderStatusChangedEvent(OrderStatusChangedEvent event) {
		log.info("Order status changed event received: {} - from {} to {}", event.getOrder().getOrderNumber(),
				event.getOldStatus(), event.getNewStatus());
		// Implementar lógica de notificación
	}
}
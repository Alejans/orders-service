package com.ecommerce.orders.application.port.out;

import com.ecommerce.orders.domain.event.DomainEvent;

public interface EventPublisher {
	void publish(DomainEvent event);
}
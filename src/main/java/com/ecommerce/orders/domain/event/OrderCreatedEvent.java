package com.ecommerce.orders.domain.event;

import com.ecommerce.orders.domain.model.Order;

import lombok.Getter;

@Getter
public class OrderCreatedEvent extends DomainEvent {
	private final Order order;

	public OrderCreatedEvent(Order order) {
		super();
		this.order = order;
	}
}
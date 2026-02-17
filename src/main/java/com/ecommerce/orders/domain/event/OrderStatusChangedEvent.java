package com.ecommerce.orders.domain.event;

import com.ecommerce.orders.domain.model.Order;
import com.ecommerce.orders.domain.model.OrderStatus;

import lombok.Getter;

@Getter
public class OrderStatusChangedEvent extends DomainEvent {
	private final Order order;
	private final OrderStatus oldStatus;
	private final OrderStatus newStatus;

	public OrderStatusChangedEvent(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
		super();
		this.order = order;
		this.oldStatus = oldStatus;
		this.newStatus = newStatus;
	}
}
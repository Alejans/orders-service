package com.ecommerce.orders.domain.exeption;

import com.ecommerce.orders.domain.model.OrderStatus;

public class InvalidStateTransitionException extends RuntimeException {

	private final OrderStatus currentStatus;
	private final OrderStatus newStatus;

	public InvalidStateTransitionException(OrderStatus currentStatus, OrderStatus newStatus) {
		super(String.format("Cannot transition from %s to %s", currentStatus, newStatus));
		this.currentStatus = currentStatus;
		this.newStatus = newStatus;
	}

	public OrderStatus getCurrentStatus() {
		return currentStatus;
	}

	public OrderStatus getNewStatus() {
		return newStatus;
	}
}
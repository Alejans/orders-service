package com.ecommerce.orders.domain.model;

public enum OrderStatus {
	CREATED, PAYMENT_PENDING, PAID, PROCESSING, SHIPPED, DELIVERED, CANCELLED;

	public boolean canTransitionTo(OrderStatus newStatus) {
		switch (this) {
		case CREATED:
			return newStatus == PAYMENT_PENDING || newStatus == CANCELLED;
		case PAYMENT_PENDING:
			return newStatus == PAID || newStatus == CANCELLED;
		case PAID:
			return newStatus == PROCESSING || newStatus == CANCELLED;
		case PROCESSING:
			return newStatus == SHIPPED || newStatus == CANCELLED;
		case SHIPPED:
			return newStatus == DELIVERED || newStatus == CANCELLED;
		case DELIVERED:
			return false; // Terminal state
		case CANCELLED:
			return false; // Terminal state
		default:
			return false;
		}
	}
}
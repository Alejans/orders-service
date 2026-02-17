package com.ecommerce.orders.application.port.in;

import java.util.List;
import java.util.Optional;

import com.ecommerce.orders.domain.model.Order;
import com.ecommerce.orders.domain.model.OrderStatus;

public interface OrderUseCase {
	Order createOrder(CreateOrderCommand command);

	Order updateOrderStatus(Long orderId, OrderStatus newStatus);

	Optional<Order> getOrderById(Long orderId);

	List<Order> getOrdersByUserId(Long userId);

	List<Order> getOrdersByStatus(OrderStatus status);
}
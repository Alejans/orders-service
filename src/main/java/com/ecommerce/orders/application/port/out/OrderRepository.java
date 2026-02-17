package com.ecommerce.orders.application.port.out;

import java.util.List;
import java.util.Optional;

import com.ecommerce.orders.domain.model.Order;
import com.ecommerce.orders.domain.model.OrderStatus;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(Long id);
    List<Order> findByUserId(Long userId);
    List<Order> findByStatus(OrderStatus status);
}
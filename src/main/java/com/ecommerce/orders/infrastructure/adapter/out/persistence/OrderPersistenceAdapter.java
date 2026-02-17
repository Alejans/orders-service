package com.ecommerce.orders.infrastructure.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.ecommerce.orders.application.port.out.OrderRepository;
import com.ecommerce.orders.domain.model.Order;
import com.ecommerce.orders.domain.model.OrderStatus;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.mapper.OrderMapper;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.repository.OrderJpaRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OrderPersistenceAdapter implements OrderRepository {

	private final OrderJpaRepository orderRepository;
	private final OrderMapper orderMapper;

	@Override
	public Order save(Order order) {
		var orderEntity = orderMapper.toEntity(order);
		var savedEntity = orderRepository.save(orderEntity);
		return orderMapper.toDomain(savedEntity);
	}

	@Override
	public Optional<Order> findById(Long id) {
		return orderRepository.findById(id).map(orderMapper::toDomain);
	}

	@Override
	public List<Order> findByUserId(Long userId) {
		return orderRepository.findByUserId(userId).stream().map(orderMapper::toDomain).collect(Collectors.toList());
	}

	@Override
	public List<Order> findByStatus(OrderStatus status) {
		return orderRepository.findByStatus(status).stream().map(orderMapper::toDomain).collect(Collectors.toList());
	}
}
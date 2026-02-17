package com.ecommerce.orders.infrastructure.adapter.out.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ecommerce.orders.domain.model.OrderStatus;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.entity.OrderEntity;

@Repository
public interface OrderJpaRepository extends JpaRepository<OrderEntity, Long> {
	List<OrderEntity> findByUserId(Long userId);

	List<OrderEntity> findByStatus(OrderStatus status);
}
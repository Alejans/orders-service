package com.ecommerce.orders.infrastructure.adapter.out.persistence.mapper;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.ecommerce.orders.domain.model.Order;
import com.ecommerce.orders.domain.model.OrderItem;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.entity.OrderEntity;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.entity.OrderItemEntity;

@Component
public class OrderMapper {

	public Order toDomain(OrderEntity entity) {
		if (entity == null) {
			return null;
		}

		Order order = Order.builder().id(entity.getId()).orderNumber(entity.getOrderNumber()).userId(entity.getUserId())
				.status(entity.getStatus()).totalAmount(entity.getTotalAmount())
				.shippingAddress(entity.getShippingAddress()).createdAt(entity.getCreatedAt())
				.updatedAt(entity.getUpdatedAt()).version(entity.getVersion()).build();

		List<OrderItem> items = entity.getItems().stream().map(this::mapItemToDomain).collect(Collectors.toList());

		order.setItems(items);

		return order;
	}

	public OrderEntity toEntity(Order domain) {
		if (domain == null) {
			return null;
		}

		OrderEntity entity = OrderEntity.builder().id(domain.getId()).orderNumber(domain.getOrderNumber())
				.userId(domain.getUserId()).status(domain.getStatus()).totalAmount(domain.getTotalAmount())
				.shippingAddress(domain.getShippingAddress()).createdAt(domain.getCreatedAt())
				.updatedAt(domain.getUpdatedAt()).version(domain.getVersion()).build();

		List<OrderItemEntity> itemEntities = domain.getItems().stream().map(item -> mapItemToEntity(item, entity))
				.collect(Collectors.toList());

		entity.setItems(itemEntities);

		return entity;
	}

	private OrderItem mapItemToDomain(OrderItemEntity entity) {
		return OrderItem.builder().id(entity.getId()).productId(entity.getProductId())
				.productName(entity.getProductName()).quantity(entity.getQuantity()).unitPrice(entity.getUnitPrice())
				.build();
	}

	private OrderItemEntity mapItemToEntity(OrderItem item, OrderEntity orderEntity) {
		return OrderItemEntity.builder().id(item.getId()).order(orderEntity).productId(item.getProductId())
				.productName(item.getProductName()).quantity(item.getQuantity()).unitPrice(item.getUnitPrice()).build();
	}
}
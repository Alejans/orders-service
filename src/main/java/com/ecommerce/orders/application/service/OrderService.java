package com.ecommerce.orders.application.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.orders.application.port.in.CreateOrderCommand;
import com.ecommerce.orders.application.port.in.OrderUseCase;
import com.ecommerce.orders.application.port.out.EventPublisher;
import com.ecommerce.orders.application.port.out.InventoryPort;
import com.ecommerce.orders.application.port.out.OrderRepository;
import com.ecommerce.orders.domain.event.OrderCreatedEvent;
import com.ecommerce.orders.domain.event.OrderStatusChangedEvent;
import com.ecommerce.orders.domain.exeption.InvalidStateTransitionException;
import com.ecommerce.orders.domain.model.Order;
import com.ecommerce.orders.domain.model.OrderItem;
import com.ecommerce.orders.domain.model.OrderStatus;
import com.ecommerce.orders.domain.model.Product;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService implements OrderUseCase {

	private final OrderRepository orderRepository;
	private final InventoryPort inventoryPort;
	private final EventPublisher eventPublisher;

	@Override
	@Transactional
	public Order createOrder(CreateOrderCommand command) {
		// Validar y reservar inventario
		validateAndReserveInventory(command);

		// Crear la orden
		Order order = Order.builder().orderNumber(generateOrderNumber()).userId(command.getUserId())
				.status(OrderStatus.CREATED).shippingAddress(command.getShippingAddress())
				.createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).version(0L).build();

		// Añadir los items a la orden
		List<OrderItem> items = command.getItems().stream().map(itemCommand -> {
			Product product = inventoryPort.getProduct(itemCommand.getProductId())
					.orElseThrow(() -> new RuntimeException("Product not found: " + itemCommand.getProductId()));

			return OrderItem.builder().productId(product.getId()).productName(product.getName())
					.quantity(itemCommand.getQuantity()).unitPrice(product.getPrice()).build();
		}).collect(Collectors.toList());

		items.forEach(order::addItem);
		order.calculateTotalAmount();

		// Guardar la orden
		Order savedOrder = orderRepository.save(order);

		// Publicar evento
		eventPublisher.publish(new OrderCreatedEvent(savedOrder));

		return savedOrder;
	}

	@Override
	@Transactional
	public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

		OrderStatus oldStatus = order.getStatus();

		if (!oldStatus.canTransitionTo(newStatus)) {
			throw new InvalidStateTransitionException(oldStatus, newStatus);
		}

		order.updateStatus(newStatus);

		// Si se cancela la orden, liberar inventario
		if (newStatus == OrderStatus.CANCELLED) {
			releaseInventory(order);
		}

		Order updatedOrder = orderRepository.save(order);

		// Publicar evento de cambio de estado
		eventPublisher.publish(new OrderStatusChangedEvent(updatedOrder, oldStatus, newStatus));

		return updatedOrder;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Order> getOrderById(Long orderId) {
		return orderRepository.findById(orderId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Order> getOrdersByUserId(Long userId) {
		return orderRepository.findByUserId(userId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Order> getOrdersByStatus(OrderStatus status) {
		return orderRepository.findByStatus(status);
	}

	private void validateAndReserveInventory(CreateOrderCommand command) {
		for (CreateOrderCommand.OrderItemCommand itemCommand : command.getItems()) {
			Long productId = itemCommand.getProductId();
			int quantity = itemCommand.getQuantity();

			// Verificar si hay suficiente inventario
			int availableStock = inventoryPort.getAvailableStock(productId);
			if (availableStock < quantity) {
				throw new RuntimeException("Insufficient inventory for product: " + productId);
			}

			// Reservar inventario
			boolean reserved = inventoryPort.reserveInventory(productId, quantity);
			if (!reserved) {
				throw new RuntimeException("Failed to reserve inventory for product: " + productId);
			}
		}
	}

	private void releaseInventory(Order order) {
		for (OrderItem item : order.getItems()) {
			inventoryPort.releaseInventory(item.getProductId(), item.getQuantity());
		}
	}

	private String generateOrderNumber() {
		return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
	}
}
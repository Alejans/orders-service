package com.ecommerce.orders.infrastructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecommerce.orders.domain.model.Order;
import com.ecommerce.orders.domain.model.OrderItem;
import com.ecommerce.orders.domain.model.OrderStatus;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.OrderPersistenceAdapter;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.entity.OrderEntity;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.entity.OrderItemEntity;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.mapper.OrderMapper;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.repository.OrderJpaRepository;

@ExtendWith(MockitoExtension.class)
class OrderPersistenceAdapterTest {

	@Mock
	private OrderJpaRepository orderRepository;

	@Mock
	private OrderMapper orderMapper;

	@InjectMocks
	private OrderPersistenceAdapter adapter;

	private Order orderDomain;
	private OrderEntity orderEntity;
	private List<Order> ordersDomain;
	private List<OrderEntity> ordersEntity;

	@BeforeEach
	void setUp() {
		// Setup domain order
		OrderItem item = OrderItem.builder().id(1L).productId(1L).productName("Test Product").quantity(2)
				.unitPrice(new BigDecimal("19.99")).build();

		orderDomain = Order.builder().id(1L).orderNumber("ORD-12345").userId(1L).status(OrderStatus.CREATED)
				.totalAmount(new BigDecimal("39.98")).shippingAddress("123 Test St").createdAt(LocalDateTime.now())
				.updatedAt(LocalDateTime.now()).items(Arrays.asList(item)).version(0L).build();

		ordersDomain = Arrays.asList(orderDomain);

		// Setup entity order
		OrderItemEntity itemEntity = OrderItemEntity.builder().id(1L).productId(1L).productName("Test Product")
				.quantity(2).unitPrice(new BigDecimal("19.99")).build();

		orderEntity = OrderEntity.builder().id(1L).orderNumber("ORD-12345").userId(1L).status(OrderStatus.CREATED)
				.totalAmount(new BigDecimal("39.98")).shippingAddress("123 Test St").createdAt(LocalDateTime.now())
				.updatedAt(LocalDateTime.now()).version(0L).build();

		itemEntity.setOrder(orderEntity);
		orderEntity.setItems(Arrays.asList(itemEntity));

		ordersEntity = Arrays.asList(orderEntity);
	}

	@Test
    void save_ShouldMapAndSaveOrder() {
        // Arrange
        when(orderMapper.toEntity(any(Order.class))).thenReturn(orderEntity);
        when(orderRepository.save(any(OrderEntity.class))).thenReturn(orderEntity);
        when(orderMapper.toDomain(any(OrderEntity.class))).thenReturn(orderDomain);

        // Act
        Order result = adapter.save(orderDomain);

        // Assert
        assertNotNull(result);
        assertEquals(orderDomain.getId(), result.getId());
        assertEquals(orderDomain.getOrderNumber(), result.getOrderNumber());
        assertEquals(orderDomain.getStatus(), result.getStatus());
        
        verify(orderMapper).toEntity(orderDomain);
        verify(orderRepository).save(orderEntity);
        verify(orderMapper).toDomain(orderEntity);
    }

	@Test
    void findById_ShouldReturnOrder_WhenExists() {
        // Arrange
        when(orderRepository.findById(1L)).thenReturn(Optional.of(orderEntity));
        when(orderMapper.toDomain(orderEntity)).thenReturn(orderDomain);

        // Act
        Optional<Order> result = adapter.findById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(orderDomain.getId(), result.get().getId());
        
        verify(orderRepository).findById(1L);
        verify(orderMapper).toDomain(orderEntity);
    }

	@Test
    void findById_ShouldReturnEmpty_WhenNotExists() {
        // Arrange
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        Optional<Order> result = adapter.findById(99L);

        // Assert
        assertFalse(result.isPresent());
        
        verify(orderRepository).findById(99L);
        verify(orderMapper, never()).toDomain(any());
    }

	@Test
    void findByUserId_ShouldReturnOrders() {
        // Arrange
        when(orderRepository.findByUserId(1L)).thenReturn(ordersEntity);
        when(orderMapper.toDomain(orderEntity)).thenReturn(orderDomain);

        // Act
        List<Order> result = adapter.findByUserId(1L);

        // Assert
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(orderDomain.getId(), result.get(0).getId());
        
        verify(orderRepository).findByUserId(1L);
        verify(orderMapper).toDomain(orderEntity);
    }

	@Test
    void findByStatus_ShouldReturnOrders() {
        // Arrange
        when(orderRepository.findByStatus(OrderStatus.CREATED)).thenReturn(ordersEntity);
        when(orderMapper.toDomain(orderEntity)).thenReturn(orderDomain);

        // Act
        List<Order> result = adapter.findByStatus(OrderStatus.CREATED);

        // Assert
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(orderDomain.getId(), result.get(0).getId());
        
        verify(orderRepository).findByStatus(OrderStatus.CREATED);
        verify(orderMapper).toDomain(orderEntity);
    }
}
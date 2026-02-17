package com.ecommerce.orders.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecommerce.orders.application.port.in.CreateOrderCommand;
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

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

	@Mock
	private OrderRepository orderRepository;

	@Mock
	private InventoryPort inventoryPort;

	@Mock
	private EventPublisher eventPublisher;

	@InjectMocks
	private OrderService orderService;

	private Product testProduct;
	private Order testOrder;
	private CreateOrderCommand createOrderCommand;

	@BeforeEach
	void setUp() {
		// Setup test product
		testProduct = Product.builder().id(1L).name("Test Product").price(new BigDecimal("19.99")).availableQuantity(10)
				.build();

		// Setup test order
		OrderItem orderItem = OrderItem.builder().id(1L).productId(1L).productName("Test Product").quantity(2)
				.unitPrice(new BigDecimal("19.99")).build();

		testOrder = Order.builder().id(1L).orderNumber("ORD-12345678").userId(1L).status(OrderStatus.CREATED)
				.totalAmount(new BigDecimal("39.98")).items(List.of(orderItem)).build();

		// Setup create order command
		CreateOrderCommand.OrderItemCommand itemCommand = CreateOrderCommand.OrderItemCommand.builder().productId(1L)
				.quantity(2).build();

		createOrderCommand = CreateOrderCommand.builder().userId(1L).items(List.of(itemCommand))
				.shippingAddress("123 Test St, Test City").build();
	}

	@Test
    void createOrder_ShouldCreateOrderSuccessfully() {
        // Arrange
        when(inventoryPort.getAvailableStock(anyLong())).thenReturn(10);
        when(inventoryPort.reserveInventory(anyLong(), anyInt())).thenReturn(true);
        when(inventoryPort.getProduct(anyLong())).thenReturn(Optional.of(testProduct));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        
        // Act
        Order result = orderService.createOrder(createOrderCommand);
        
        // Assert
        assertNotNull(result);
        assertEquals(testOrder.getId(), result.getId());
        assertEquals(testOrder.getOrderNumber(), result.getOrderNumber());
        assertEquals(OrderStatus.CREATED, result.getStatus());
        
        verify(inventoryPort).getAvailableStock(1L);
        verify(inventoryPort).reserveInventory(1L, 2);
        verify(inventoryPort).getProduct(1L);
        verify(orderRepository).save(any(Order.class));
        verify(eventPublisher).publish(any(OrderCreatedEvent.class));
    }

	@Test
    void createOrder_ShouldThrowException_WhenInsufficientInventory() {
        // Arrange
        when(inventoryPort.getAvailableStock(anyLong())).thenReturn(1); // Only 1 available, but trying to order 2
        
        // Act & Assert
        assertThrows(RuntimeException.class, () -> orderService.createOrder(createOrderCommand));
        verify(inventoryPort).getAvailableStock(1L);
        verify(inventoryPort, never()).reserveInventory(anyLong(), anyInt());
        verify(orderRepository, never()).save(any(Order.class));
    }

	@Test
    void updateOrderStatus_ShouldUpdateStatusSuccessfully() {
        // Arrange
        when(orderRepository.findById(anyLong())).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        
        // Act
        Order result = orderService.updateOrderStatus(1L, OrderStatus.PAYMENT_PENDING);
        
        // Assert
        assertNotNull(result);
        assertEquals(OrderStatus.PAYMENT_PENDING, result.getStatus());
        
        verify(orderRepository).findById(1L);
        verify(orderRepository).save(any(Order.class));
        verify(eventPublisher).publish(any(OrderStatusChangedEvent.class));
    }

	@Test
	void updateOrderStatus_ShouldThrowException_WhenInvalidTransition() {
		// Arrange
		testOrder.setStatus(OrderStatus.CREATED);
		when(orderRepository.findById(anyLong())).thenReturn(Optional.of(testOrder));

		// Act & Assert
		assertThrows(InvalidStateTransitionException.class,
				() -> orderService.updateOrderStatus(1L, OrderStatus.DELIVERED));

		verify(orderRepository).findById(1L);
		verify(orderRepository, never()).save(any(Order.class));
	}

	@Test
    void getOrderById_ShouldReturnOrder_WhenOrderExists() {
        // Arrange
        when(orderRepository.findById(anyLong())).thenReturn(Optional.of(testOrder));
        
        // Act
        Optional<Order> result = orderService.getOrderById(1L);
        
        // Assert
        assertTrue(result.isPresent());
        assertEquals(testOrder.getId(), result.get().getId());
        
        verify(orderRepository).findById(1L);
    }

	@Test
    void getOrdersByUserId_ShouldReturnOrders() {
        // Arrange
        when(orderRepository.findByUserId(anyLong())).thenReturn(List.of(testOrder));
        
        // Act
        List<Order> result = orderService.getOrdersByUserId(1L);
        
        // Assert
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(testOrder.getId(), result.get(0).getId());
        
        verify(orderRepository).findByUserId(1L);
    }

	@Test
    void getOrdersByStatus_ShouldReturnOrders() {
        // Arrange
        when(orderRepository.findByStatus(any(OrderStatus.class))).thenReturn(List.of(testOrder));
        
        // Act
        List<Order> result = orderService.getOrdersByStatus(OrderStatus.CREATED);
        
        // Assert
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(testOrder.getId(), result.get(0).getId());
        
        verify(orderRepository).findByStatus(OrderStatus.CREATED);
    }
}
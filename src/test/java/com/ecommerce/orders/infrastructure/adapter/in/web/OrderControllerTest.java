package com.ecommerce.orders.infrastructure.adapter.in.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.ecommerce.orders.application.port.in.CreateOrderCommand;
import com.ecommerce.orders.application.port.in.OrderUseCase;
import com.ecommerce.orders.domain.model.Order;
import com.ecommerce.orders.domain.model.OrderItem;
import com.ecommerce.orders.domain.model.OrderStatus;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

	private MockMvc mockMvc;

	@Mock
	private OrderUseCase orderUseCase;

	@InjectMocks
	private OrderController orderController;

	private ObjectMapper objectMapper = new ObjectMapper();

	private Order testOrder;
	private List<Order> testOrders;
	private CreateOrderCommand createOrderCommand;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(orderController).build();
		objectMapper.findAndRegisterModules(); // Para manejar LocalDateTime

		// Setup test order
		OrderItem orderItem = OrderItem.builder().id(1L).productId(1L).productName("Test Product").quantity(2)
				.unitPrice(new BigDecimal("19.99")).build();

		testOrder = Order.builder().id(1L).orderNumber("ORD-12345678").userId(1L).status(OrderStatus.CREATED)
				.totalAmount(new BigDecimal("39.98")).shippingAddress("123 Test St, Test City")
				.createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).items(Arrays.asList(orderItem)).build();

		testOrders = Arrays.asList(testOrder);

		// Setup create order command
		CreateOrderCommand.OrderItemCommand itemCommand = CreateOrderCommand.OrderItemCommand.builder().productId(1L)
				.quantity(2).build();

		createOrderCommand = CreateOrderCommand.builder().userId(1L).items(Arrays.asList(itemCommand))
				.shippingAddress("123 Test St, Test City").build();
	}

	@Test
    void createOrder_ShouldReturnCreatedOrder() throws Exception {
        // Arrange
        when(orderUseCase.createOrder(any(CreateOrderCommand.class))).thenReturn(testOrder);
        
        // Act & Assert - usando MockMvc directamente sin Spring Security
        mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createOrderCommand)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(testOrder.getId()))
                .andExpect(jsonPath("$.orderNumber").value(testOrder.getOrderNumber()))
                .andExpect(jsonPath("$.status").value(testOrder.getStatus().toString()));
        
        verify(orderUseCase).createOrder(any(CreateOrderCommand.class));
    }

	@Test
    void getOrderById_ShouldReturnOrder() throws Exception {
        // Arrange
        when(orderUseCase.getOrderById(anyLong())).thenReturn(Optional.of(testOrder));
        
        // Act & Assert
        mockMvc.perform(get("/api/v1/orders/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testOrder.getId()))
                .andExpect(jsonPath("$.orderNumber").value(testOrder.getOrderNumber()));
        
        verify(orderUseCase).getOrderById(1L);
    }

	@Test
    void getOrderById_ShouldReturnNotFound_WhenOrderDoesNotExist() throws Exception {
        // Arrange
        when(orderUseCase.getOrderById(anyLong())).thenReturn(Optional.empty());
        
        // Act & Assert
        mockMvc.perform(get("/api/v1/orders/{id}", 1L))
                .andExpect(status().isNotFound());
        
        verify(orderUseCase).getOrderById(1L);
    }

	@Test
    void getOrdersByUserId_ShouldReturnOrders() throws Exception {
        // Arrange
        when(orderUseCase.getOrdersByUserId(anyLong())).thenReturn(testOrders);
        
        // Act & Assert
        mockMvc.perform(get("/api/v1/orders")
                .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testOrder.getId()))
                .andExpect(jsonPath("$[0].orderNumber").value(testOrder.getOrderNumber()));
        
        verify(orderUseCase).getOrdersByUserId(1L);
    }

	@Test
    void getOrdersByStatus_ShouldReturnOrders() throws Exception {
        // Arrange
        when(orderUseCase.getOrdersByStatus(any(OrderStatus.class))).thenReturn(testOrders);
        
        // Act & Assert
        mockMvc.perform(get("/api/v1/orders/status/{status}", "CREATED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testOrder.getId()))
                .andExpect(jsonPath("$[0].orderNumber").value(testOrder.getOrderNumber()));
        
        verify(orderUseCase).getOrdersByStatus(OrderStatus.CREATED);
    }

	@Test
	void updateOrderStatus_ShouldReturnUpdatedOrder() throws Exception {
		// Arrange
		Order updatedOrder = testOrder;
		updatedOrder.setStatus(OrderStatus.PAYMENT_PENDING);
		when(orderUseCase.updateOrderStatus(anyLong(), any(OrderStatus.class))).thenReturn(updatedOrder);

		// Act & Assert
		mockMvc.perform(put("/api/v1/orders/{id}/status", 1L).param("status", "PAYMENT_PENDING"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.id").value(updatedOrder.getId()))
				.andExpect(jsonPath("$.status").value(updatedOrder.getStatus().toString()));

		verify(orderUseCase).updateOrderStatus(1L, OrderStatus.PAYMENT_PENDING);
	}
}
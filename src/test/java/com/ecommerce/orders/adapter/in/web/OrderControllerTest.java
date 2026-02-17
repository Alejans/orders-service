package com.ecommerce.orders.adapter.in.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.ecommerce.orders.application.port.in.CreateOrderCommand;
import com.ecommerce.orders.application.port.in.OrderUseCase;
import com.ecommerce.orders.domain.model.Order;
import com.ecommerce.orders.domain.model.OrderItem;
import com.ecommerce.orders.domain.model.OrderStatus;
import com.ecommerce.orders.domain.service.UserDetailsServiceImpl;
import com.ecommerce.orders.infrastructure.adapter.in.web.OrderController;
import com.ecommerce.orders.infrastructure.security.jwt.JwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(controllers = OrderController.class)
@Disabled("Deshabilitado temporalmente hasta compleetas la implementacion")
public class OrderControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockBean
	private OrderUseCase orderUseCase;

	@MockBean
	private JwtAuthenticationFilter jwtAuthenticationFilter;

	@MockBean
	private UserDetailsServiceImpl userDetailsService;

	private Order testOrder;
	private CreateOrderCommand createOrderCommand;

	@BeforeEach
	void setUp() {
		// Setup test order
		OrderItem orderItem = OrderItem.builder().id(1L).productId(1L).productName("Test Product").quantity(2)
				.unitPrice(new BigDecimal("19.99")).build();

		testOrder = Order.builder().id(1L).orderNumber("ORD-12345678").userId(1L).status(OrderStatus.CREATED)
				.totalAmount(new BigDecimal("39.98")).shippingAddress("123 Test St, Test City")
				.createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).items(List.of(orderItem)).build();

		// Setup create order command
		CreateOrderCommand.OrderItemCommand itemCommand = CreateOrderCommand.OrderItemCommand.builder().productId(1L)
				.quantity(2).build();

		createOrderCommand = CreateOrderCommand.builder().userId(1L).items(List.of(itemCommand))
				.shippingAddress("123 Test St, Test City").build();
	}

	@Test
    @WithMockUser(roles = "USER")
    void createOrder_ShouldReturnCreatedOrder() throws Exception {
        // Arrange
        when(orderUseCase.createOrder(any(CreateOrderCommand.class))).thenReturn(testOrder);
        
        // Act & Assert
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
    @WithMockUser(roles = "USER")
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
    @WithMockUser(roles = "USER")
    void getOrderById_ShouldReturnNotFound_WhenOrderDoesNotExist() throws Exception {
        // Arrange
        when(orderUseCase.getOrderById(anyLong())).thenReturn(Optional.empty());
        
        // Act & Assert
        mockMvc.perform(get("/api/v1/orders/{id}", 1L))
                .andExpect(status().isNotFound());
        
        verify(orderUseCase).getOrderById(1L);
    }

	@Test
    @WithMockUser(roles = "ADMIN")
    void getOrdersByUserId_ShouldReturnOrders() throws Exception {
        // Arrange
        when(orderUseCase.getOrdersByUserId(anyLong())).thenReturn(List.of(testOrder));
        
        // Act & Assert
        mockMvc.perform(get("/api/v1/orders")
                .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testOrder.getId()))
                .andExpect(jsonPath("$[0].orderNumber").value(testOrder.getOrderNumber()));
        
        verify(orderUseCase).getOrdersByUserId(1L);
    }
}
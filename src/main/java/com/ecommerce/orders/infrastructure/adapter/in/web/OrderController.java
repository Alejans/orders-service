package com.ecommerce.orders.infrastructure.adapter.in.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.orders.application.port.in.CreateOrderCommand;
import com.ecommerce.orders.application.port.in.OrderUseCase;
import com.ecommerce.orders.domain.model.Order;
import com.ecommerce.orders.domain.model.OrderStatus;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Orders management API")
@SecurityRequirement(name = "JWT")
public class OrderController {

	private final OrderUseCase orderUseCase;

	@PostMapping
	@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
	@Operation(summary = "Create a new order", description = "Creates a new order with the provided items", responses = {
			@ApiResponse(responseCode = "201", description = "Order created successfully"),
			@ApiResponse(responseCode = "400", description = "Invalid input"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden") })
	public ResponseEntity<Order> createOrder(@Valid @RequestBody CreateOrderCommand command) {
		Order createdOrder = orderUseCase.createOrder(command);
		return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
	@Operation(summary = "Get order by ID", description = "Retrieves an order by its ID", responses = {
			@ApiResponse(responseCode = "200", description = "Order found"),
			@ApiResponse(responseCode = "404", description = "Order not found"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden") })
	public ResponseEntity<Order> getOrderById(
			@Parameter(description = "Order ID", required = true) @PathVariable Long id) {
		return orderUseCase.getOrderById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
	}

	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Get orders by user ID", description = "Retrieves all orders for a specific user", responses = {
			@ApiResponse(responseCode = "200", description = "Orders found"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden") })
	public ResponseEntity<List<Order>> getOrdersByUserId(
			@Parameter(description = "User ID", required = true) @RequestParam Long userId) {
		List<Order> orders = orderUseCase.getOrdersByUserId(userId);
		return ResponseEntity.ok(orders);
	}

	@GetMapping("/status/{status}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Get orders by status", description = "Retrieves all orders with a specific status", responses = {
			@ApiResponse(responseCode = "200", description = "Orders found"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden") })
	public ResponseEntity<List<Order>> getOrdersByStatus(
			@Parameter(description = "Order status", required = true) @PathVariable OrderStatus status) {
		List<Order> orders = orderUseCase.getOrdersByStatus(status);
		return ResponseEntity.ok(orders);
	}

	@PutMapping("/{id}/status")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Update order status", description = "Updates the status of an existing order", responses = {
			@ApiResponse(responseCode = "200", description = "Order status updated successfully"),
			@ApiResponse(responseCode = "400", description = "Invalid status transition"),
			@ApiResponse(responseCode = "404", description = "Order not found"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden") })
	public ResponseEntity<Order> updateOrderStatus(
			@Parameter(description = "Order ID", required = true) @PathVariable Long id,
			@Parameter(description = "New status", required = true) @RequestParam OrderStatus status) {
		Order updatedOrder = orderUseCase.updateOrderStatus(id, status);
		return ResponseEntity.ok(updatedOrder);
	}
}
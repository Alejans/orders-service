package com.ecommerce.orders.application.port.in;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderCommand {
	@NotNull
	private Long userId;

	@NotEmpty
	private List<OrderItemCommand> items;

	private String shippingAddress;

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class OrderItemCommand {
		@NotNull
		private Long productId;

		@NotNull
		private Integer quantity;
	}
}

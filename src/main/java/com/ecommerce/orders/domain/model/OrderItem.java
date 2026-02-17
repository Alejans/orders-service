package com.ecommerce.orders.domain.model;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
	private Long id;
	private Long productId;
	private String productName;
	private int quantity;
	private BigDecimal unitPrice;
}
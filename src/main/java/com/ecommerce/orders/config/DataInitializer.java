package com.ecommerce.orders.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.ecommerce.orders.infrastructure.adapter.out.persistence.entity.ProductEntity;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.repository.ProductJpaRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@RequiredArgsConstructor
@Profile("!test")
public class DataInitializer {

	private final ProductJpaRepository productRepository;

	@Bean
	public CommandLineRunner initData() {
		return args -> {
			// Solo inicializar si no hay datos
			if (productRepository.count() == 0) {
				log.info("Initializing sample data...");

				// Crear algunos productos de ejemplo
				productRepository.save(ProductEntity.builder().name("Smartphone XYZ")
						.description("Latest model with high resolution camera").price(new BigDecimal("599.99"))
						.availableQuantity(100).build());

				productRepository.save(
						ProductEntity.builder().name("Laptop Pro").description("Powerful laptop for professionals")
								.price(new BigDecimal("1299.99")).availableQuantity(50).build());

				productRepository.save(ProductEntity.builder().name("Wireless Headphones")
						.description("Noise cancelling with long battery life").price(new BigDecimal("129.99"))
						.availableQuantity(200).build());

				log.info("Sample data initialized successfully");
			}
		};
	}
}
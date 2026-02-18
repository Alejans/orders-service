package com.ecommerce.orders.infrastructure.config;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ecommerce.orders.infrastructure.config.PasswordConfig;

class PasswordConfigTest {

	@Test
	void passwordEncoder_ShouldReturnBCryptPasswordEncoder() {
		// Arrange
		PasswordConfig config = new PasswordConfig();

		// Act
		PasswordEncoder encoder = config.passwordEncoder();

		// Assert
		assertNotNull(encoder);
		assertTrue(encoder.getClass().getName().contains("BCrypt"));
	}
}
package com.ecommerce.orders.security.jwt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

import com.ecommerce.orders.infrastructure.security.UserPrincipal;
import com.ecommerce.orders.infrastructure.security.jwt.JwtService;

class JwtServiceTest {

	private JwtService jwtService;
	private UserDetails userDetails;

	@BeforeEach
	void setUp() {
		jwtService = new JwtService();
		// Using reflection to set the secret key for testing
		try {
			java.lang.reflect.Field secretField = JwtService.class.getDeclaredField("secretKey");
			secretField.setAccessible(true);
			secretField.set(jwtService, "testSecretKeyThatIsLongEnoughForHS256Algorithm");

			java.lang.reflect.Field expirationField = JwtService.class.getDeclaredField("jwtExpiration");
			expirationField.setAccessible(true);
			expirationField.set(jwtService, 3600000L); // 1 hour
		} catch (Exception e) {
			e.printStackTrace();
		}

		userDetails = UserPrincipal.builder().id(1L).username("testuser").password("password")
				.roles(Collections.singletonList("USER")).enabled(true).build();
	}

	@Test
	void generateToken_ShouldGenerateValidToken() {
		// Act
		String token = jwtService.generateToken(userDetails);

		// Assert
		assertNotNull(token);
		assertTrue(token.length() > 0);
	}

	@Test
	void validateToken_ShouldReturnTrue_ForValidToken() {
		// Arrange
		String token = jwtService.generateToken(userDetails);

		// Act
		boolean isValid = jwtService.validateToken(token, userDetails);

		// Assert
		assertTrue(isValid);
	}

	@Test
	void extractUsername_ShouldReturnCorrectUsername() {
		// Arrange
		String token = jwtService.generateToken(userDetails);

		// Act
		String username = jwtService.extractUsername(token);

		// Assert
		assertEquals("testuser", username);
	}
}
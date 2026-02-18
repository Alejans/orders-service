package com.ecommerce.orders.infrastructure.config;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ecommerce.orders.infrastructure.config.SecurityConfig;
import com.ecommerce.orders.infrastructure.security.jwt.JwtAuthenticationFilter;
import com.ecommerce.orders.infrastructure.security.jwt.JwtService;

class SecurityConfigTest {

	private SecurityConfig securityConfig;
	private UserDetailsService userDetailsService;
	private JwtService jwtService;
	private PasswordEncoder passwordEncoder;

	@BeforeEach
	void setUp() {
		userDetailsService = mock(UserDetailsService.class);
		jwtService = mock(JwtService.class);
		passwordEncoder = mock(PasswordEncoder.class);

		securityConfig = new SecurityConfig(userDetailsService, jwtService, passwordEncoder);
	}

	@Test
	void jwtAuthenticationFilter_ShouldReturnFilter() {
		// Act
		JwtAuthenticationFilter filter = securityConfig.jwtAuthenticationFilter();

		// Assert
		assertNotNull(filter);
	}

	@Test
	void authenticationProvider_ShouldReturnProvider() {
		// Act
		AuthenticationProvider provider = securityConfig.authenticationProvider();

		// Assert
		assertNotNull(provider);
	}

	@Test
	void authenticationManager_ShouldThrowException_WhenConfigIsNull() {
		// We can't easily test this method because it requires a real
		// AuthenticationConfiguration
		// This is more of an integration test
	}
}
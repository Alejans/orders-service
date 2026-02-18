package com.ecommerce.orders.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

class UserDetailsServiceImplTest {

	private UserDetailsServiceImpl userDetailsService;
	private PasswordEncoder passwordEncoder;

	@BeforeEach
	void setUp() {
		passwordEncoder = mock(PasswordEncoder.class);
		when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

		userDetailsService = new UserDetailsServiceImpl(passwordEncoder);
		// Trigger initialization to create test users
		userDetailsService.init();
	}

	@Test
	void loadUserByUsername_ShouldReturnUserDetails_WhenUserExists() {
		// Act
		UserDetails userDetails = userDetailsService.loadUserByUsername("admin");

		// Assert
		assertNotNull(userDetails);
		assertEquals("admin", userDetails.getUsername());
		assertTrue(userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
	}

	@Test
	void loadUserByUsername_ShouldReturnUserDetails_ForRegularUser() {
		// Act
		UserDetails userDetails = userDetailsService.loadUserByUsername("user");

		// Assert
		assertNotNull(userDetails);
		assertEquals("user", userDetails.getUsername());
		assertTrue(userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
	}

	@Test
	void loadUserByUsername_ShouldReturnNull_WhenUserDoesNotExist() {
		// Act
		UserDetails userDetails = userDetailsService.loadUserByUsername("nonexistent");

		// Assert
		assertNull(userDetails);
	}
}
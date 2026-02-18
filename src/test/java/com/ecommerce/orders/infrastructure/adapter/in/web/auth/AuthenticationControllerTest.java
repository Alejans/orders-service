package com.ecommerce.orders.infrastructure.adapter.in.web.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import com.ecommerce.orders.infrastructure.security.jwt.JwtService;

class AuthenticationControllerTest {

	@Mock
	private AuthenticationManager authenticationManager;

	@Mock
	private JwtService jwtService;

	@InjectMocks
	private AuthenticationController controller;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	void authenticate_ShouldReturnToken_WhenCredentialsAreValid() {
		// Arrange
		AuthenticationRequest request = new AuthenticationRequest("admin", "admin");

		Authentication authentication = mock(Authentication.class);
		UserDetails userDetails = User.withUsername("admin").password("admin").authorities("ROLE_ADMIN").build();

		when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
				.thenReturn(authentication);
		when(authentication.getPrincipal()).thenReturn(userDetails);
		when(jwtService.generateToken(any(UserDetails.class))).thenReturn("test.jwt.token");

		// Act
		ResponseEntity<AuthenticationResponse> response = controller.authenticate(request);

		// Assert
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals("test.jwt.token", response.getBody().getToken());

		verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
		verify(jwtService).generateToken(any(UserDetails.class));
	}

	@Test
	void authenticate_RequestAndResponse_ShouldHaveProperGettersAndSetters() {
		// Test AuthenticationRequest
		AuthenticationRequest request = new AuthenticationRequest();
		request.setUsername("testuser");
		request.setPassword("password");

		assertEquals("testuser", request.getUsername());
		assertEquals("password", request.getPassword());

		// Test AuthenticationRequest Builder
		AuthenticationRequest builtRequest = AuthenticationRequest.builder().username("admin").password("adminpass")
				.build();

		assertEquals("admin", builtRequest.getUsername());
		assertEquals("adminpass", builtRequest.getPassword());

		// Test AuthenticationResponse
		AuthenticationResponse response = new AuthenticationResponse();
		response.setToken("jwt.token");

		assertEquals("jwt.token", response.getToken());

		// Test AuthenticationResponse Builder
		AuthenticationResponse builtResponse = AuthenticationResponse.builder().token("another.token").build();

		assertEquals("another.token", builtResponse.getToken());
	}
}
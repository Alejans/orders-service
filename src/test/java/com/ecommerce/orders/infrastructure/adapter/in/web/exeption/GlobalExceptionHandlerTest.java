package com.ecommerce.orders.infrastructure.adapter.in.web.exeption;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;

import com.ecommerce.orders.domain.exeption.InvalidStateTransitionException;
import com.ecommerce.orders.domain.model.OrderStatus;

import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.OptimisticLockException;

class GlobalExceptionHandlerTest {

	private GlobalExceptionHandler exceptionHandler;

	@BeforeEach
	void setUp() {
		exceptionHandler = new GlobalExceptionHandler();
	}

	@Test
	void handleEntityNotFoundException_ShouldReturnNotFound() {
		// Arrange
		EntityNotFoundException ex = new EntityNotFoundException("Entity not found");

		// Act
		ResponseEntity<ApiErrorResponse> response = exceptionHandler.handleEntityNotFoundException(ex);

		// Assert
		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
		assertEquals("Entity not found", response.getBody().getMessage());
		assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
		assertNotNull(response.getBody().getTimestamp());
	}

	@Test
	void handleInvalidStateTransitionException_ShouldReturnBadRequest() {
		// Arrange
		InvalidStateTransitionException ex = new InvalidStateTransitionException(OrderStatus.CREATED,
				OrderStatus.DELIVERED);

		// Act
		ResponseEntity<ApiErrorResponse> response = exceptionHandler.handleInvalidStateTransitionException(ex);

		// Assert
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertTrue(response.getBody().getMessage().contains("Cannot transition from"));
		assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
	}

	@Test
	void handleMethodArgumentNotValidException_ShouldReturnBadRequest() {
		// Arrange
		MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
		org.springframework.validation.BindingResult bindingResult = mock(
				org.springframework.validation.BindingResult.class);
		org.springframework.validation.ObjectError error = mock(org.springframework.validation.ObjectError.class);

		when(ex.getBindingResult()).thenReturn(bindingResult);
		when(bindingResult.getAllErrors()).thenReturn(java.util.List.of(error));
		when(error.getDefaultMessage()).thenReturn("Invalid input");

		// Act
		ResponseEntity<ApiErrorResponse> response = exceptionHandler.handleValidationExceptions(ex);

		// Assert
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("Invalid input", response.getBody().getMessage());
	}

	@Test
	void handleOptimisticLockException_ShouldReturnConflict() {
		// Arrange
		OptimisticLockException ex = new OptimisticLockException("Concurrent modification");

		// Act
		ResponseEntity<ApiErrorResponse> response = exceptionHandler.handleOptimisticLockException(ex);

		// Assert
		assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
		assertTrue(response.getBody().getMessage().contains("modified by another transaction"));
	}

	@Test
	void handleBadCredentialsException_ShouldReturnUnauthorized() {
		// Arrange
		BadCredentialsException ex = new BadCredentialsException("Bad credentials");

		// Act
		ResponseEntity<ApiErrorResponse> response = exceptionHandler.handleBadCredentialsException(ex);

		// Assert
		assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
		assertEquals("Invalid username or password", response.getBody().getMessage());
	}

	@Test
	void handleAccessDeniedException_ShouldReturnForbidden() {
		// Arrange
		AccessDeniedException ex = new AccessDeniedException("Access denied");

		// Act
		ResponseEntity<ApiErrorResponse> response = exceptionHandler.handleAccessDeniedException(ex);

		// Assert
		assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
		assertEquals("Access denied", response.getBody().getMessage());
	}

	@Test
	void handleGenericException_ShouldReturnInternalServerError() {
		// Arrange
		Exception ex = new Exception("Unexpected error");

		// Act
		ResponseEntity<ApiErrorResponse> response = exceptionHandler.handleGenericException(ex);

		// Assert
		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
		assertTrue(response.getBody().getMessage().contains("unexpected error"));
	}
}
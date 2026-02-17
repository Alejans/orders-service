package com.ecommerce.orders.infrastructure.adapter.in.web.exeption;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.ecommerce.orders.domain.exeption.InvalidStateTransitionException;

import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.OptimisticLockException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(EntityNotFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleEntityNotFoundException(EntityNotFoundException ex) {
		log.error("Resource not found", ex);
		return createErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage());
	}

	@ExceptionHandler(InvalidStateTransitionException.class)
	public ResponseEntity<ApiErrorResponse> handleInvalidStateTransitionException(InvalidStateTransitionException ex) {
		log.error("Invalid state transition", ex);
		return createErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
		log.error("Validation error", ex);
		String errorMessage = ex.getBindingResult().getAllErrors().get(0).getDefaultMessage();
		return createErrorResponse(HttpStatus.BAD_REQUEST, errorMessage);
	}

	@ExceptionHandler(OptimisticLockException.class)
	public ResponseEntity<ApiErrorResponse> handleOptimisticLockException(OptimisticLockException ex) {
		log.error("Concurrent modification detected", ex);
		return createErrorResponse(HttpStatus.CONFLICT,
				"The resource was modified by another transaction. Please try again.");
	}

	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<ApiErrorResponse> handleBadCredentialsException(BadCredentialsException ex) {
		log.error("Authentication failed", ex);
		return createErrorResponse(HttpStatus.UNAUTHORIZED, "Invalid username or password");
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiErrorResponse> handleAccessDeniedException(AccessDeniedException ex) {
		log.error("Access denied", ex);
		return createErrorResponse(HttpStatus.FORBIDDEN, "Access denied");
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleGenericException(Exception ex) {
		log.error("Unexpected error", ex);
		return createErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,
				"An unexpected error occurred. Please try again later.");
	}

	private ResponseEntity<ApiErrorResponse> createErrorResponse(HttpStatus status, String message) {
		ApiErrorResponse errorResponse = ApiErrorResponse.builder().timestamp(LocalDateTime.now())
				.status(status.value()).error(status.getReasonPhrase()).message(message).build();

		return new ResponseEntity<>(errorResponse, status);
	}
}
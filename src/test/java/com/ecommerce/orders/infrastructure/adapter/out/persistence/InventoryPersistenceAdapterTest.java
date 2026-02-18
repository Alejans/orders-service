package com.ecommerce.orders.infrastructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecommerce.orders.domain.model.Product;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.entity.ProductEntity;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.mapper.ProductMapper;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.repository.ProductJpaRepository;

@ExtendWith(MockitoExtension.class)
class InventoryPersistenceAdapterTest {

	@Mock
	private ProductJpaRepository productRepository;

	@Mock
	private ProductMapper productMapper;

	@InjectMocks
	private InventoryPersistenceAdapter adapter;

	private Product productDomain;
	private ProductEntity productEntity;

	@BeforeEach
	void setUp() {
		// Setup domain product
		productDomain = Product.builder().id(1L).name("Test Product").description("Test Description")
				.price(new BigDecimal("19.99")).availableQuantity(10).version(0L).build();

		// Setup entity product
		productEntity = ProductEntity.builder().id(1L).name("Test Product").description("Test Description")
				.price(new BigDecimal("19.99")).availableQuantity(10).version(0L).build();
	}

	@Test
    void reserveInventory_ShouldReturnTrue_WhenSufficientStock() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(productEntity));
        when(productRepository.save(any(ProductEntity.class))).thenReturn(productEntity);
        
        // Act
        boolean result = adapter.reserveInventory(1L, 5);
        
        // Assert
        assertTrue(result);
        assertEquals(5, productEntity.getAvailableQuantity());
        verify(productRepository).findById(1L);
        verify(productRepository).save(productEntity);
    }

	@Test
    void reserveInventory_ShouldReturnFalse_WhenInsufficientStock() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(productEntity));
        
        // Act
        boolean result = adapter.reserveInventory(1L, 15);
        
        // Assert
        assertFalse(result);
        assertEquals(10, productEntity.getAvailableQuantity()); // Should not change
        verify(productRepository).findById(1L);
        verify(productRepository, never()).save(any());
    }

	@Test
    void reserveInventory_ShouldReturnFalse_WhenProductNotFound() {
        // Arrange
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        
        // Act
        boolean result = adapter.reserveInventory(99L, 5);
        
        // Assert
        assertFalse(result);
        verify(productRepository).findById(99L);
        verify(productRepository, never()).save(any());
    }

	@Test
    void releaseInventory_ShouldReturnTrue_WhenProductFound() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(productEntity));
        when(productRepository.save(any(ProductEntity.class))).thenReturn(productEntity);
        
        // Act
        boolean result = adapter.releaseInventory(1L, 5);
        
        // Assert
        assertTrue(result);
        assertEquals(15, productEntity.getAvailableQuantity());
        verify(productRepository).findById(1L);
        verify(productRepository).save(productEntity);
    }

	@Test
    void releaseInventory_ShouldReturnFalse_WhenProductNotFound() {
        // Arrange
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        
        // Act
        boolean result = adapter.releaseInventory(99L, 5);
        
        // Assert
        assertFalse(result);
        verify(productRepository).findById(99L);
        verify(productRepository, never()).save(any());
    }

	@Test
    void getProduct_ShouldReturnProduct_WhenFound() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(productEntity));
        when(productMapper.toDomain(productEntity)).thenReturn(productDomain);
        
        // Act
        Optional<Product> result = adapter.getProduct(1L);
        
        // Assert
        assertTrue(result.isPresent());
        assertEquals(productDomain.getId(), result.get().getId());
        verify(productRepository).findById(1L);
        verify(productMapper).toDomain(productEntity);
    }

	@Test
    void getProduct_ShouldReturnEmpty_WhenNotFound() {
        // Arrange
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        
        // Act
        Optional<Product> result = adapter.getProduct(99L);
        
        // Assert
        assertFalse(result.isPresent());
        verify(productRepository).findById(99L);
        verify(productMapper, never()).toDomain(any());
    }

	@Test
    void getAvailableStock_ShouldReturnQuantity_WhenProductFound() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(productEntity));
        
        // Act
        int result = adapter.getAvailableStock(1L);
        
        // Assert
        assertEquals(10, result);
        verify(productRepository).findById(1L);
    }

	@Test
    void getAvailableStock_ShouldReturnZero_WhenProductNotFound() {
        // Arrange
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        
        // Act
        int result = adapter.getAvailableStock(99L);
        
        // Assert
        assertEquals(0, result);
        verify(productRepository).findById(99L);
    }
}

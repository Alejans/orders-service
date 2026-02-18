package com.ecommerce.orders.config;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.CommandLineRunner;

import com.ecommerce.orders.infrastructure.adapter.out.persistence.entity.ProductEntity;
import com.ecommerce.orders.infrastructure.adapter.out.persistence.repository.ProductJpaRepository;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

	@Mock
	private ProductJpaRepository productRepository;

	@InjectMocks
	private DataInitializer dataInitializer;

	@BeforeEach
	void setUp() {
	}

	@Test
    void initData_ShouldInitializeProducts_WhenRepositoryIsEmpty() throws Exception {
        // Arrange
        when(productRepository.count()).thenReturn(0L);

        // Act
        CommandLineRunner runner = dataInitializer.initData();
        runner.run();

        // Assert
        verify(productRepository, times(3)).save(any(ProductEntity.class));
    }

	@Test
    void initData_ShouldNotInitializeProducts_WhenRepositoryIsNotEmpty() throws Exception {
        // Arrange
        when(productRepository.count()).thenReturn(5L);

        // Act
        CommandLineRunner runner = dataInitializer.initData();
        runner.run();

        // Assert
        verify(productRepository, never()).save(any(ProductEntity.class));
    }
}
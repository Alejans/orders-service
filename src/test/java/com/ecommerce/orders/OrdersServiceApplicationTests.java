package com.ecommerce.orders;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = OrdersServiceApplication.class)
@ActiveProfiles("test")
class OrdersServiceApplicationTest {

	@Test
	void main_ShouldStartApplication() {
		// Esta prueba simplemente verifica que la aplicación puede iniciarse
		OrdersServiceApplication.main(new String[] {});
	}
}
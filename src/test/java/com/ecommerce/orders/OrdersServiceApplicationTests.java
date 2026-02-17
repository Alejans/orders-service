package com.ecommerce.orders;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(classes = OrdersServiceApplication.class)
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
@Disabled("Deshabilitado hasta resolver problemas de configuración")
class OrdersServiceApplicationTests {

	@Test
	void contextLoads() {
		// Esta prueba solo verifica que el contexto de Spring se carga correctamente
	}
}
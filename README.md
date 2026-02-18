# 🛒 E-commerce Orders Microservice

Microservicio robusto para la gestión de pedidos en una plataforma de e-commerce de alto tráfico, implementado con **Arquitectura Hexagonal**, **Spring Boot 3.5** y **Java 17**.

---

## ✨ Características Principales
* **Gestión de pedidos:** Creación, actualización y consulta con manejo de estados.
* **Validación de inventario:** Reserva y liberación en tiempo real con concurrencia.
* **Seguridad:** Autenticación JWT y autorización basada en roles (USER/ADMIN).
* **Alta concurrencia:** Bloqueos optimistas para actualizaciones seguras.
* **Arquitectura Hexagonal:** Separación total entre dominio, aplicación y adaptadores.
* **Notificaciones:** Sistema de eventos asíncronos para cambios de estado.

---

## 🛠️ Tecnologías Utilizadas
* **Backend:** Java 17, Spring Boot 3.5, Spring Security (JWT).
* **Persistencia:** Spring Data JPA, PostgreSQL 13+.
* **Testing:** JUnit 5, Mockito, JaCoCo, Apache JMeter.
* **Documentación:** OpenAPI/Swagger (en desarrollo).

---

## 🚀 Configuración e Instalación

### 1. Requisitos
* Java 17 o superior.
* Maven 3.6.3 o superior.
* PostgreSQL 13 o superior (Crear DB: `CREATE DATABASE ecommerce_orders;`).

### 2. Puesta en marcha (Clonar, Configurar y Ejecutar)
Ejecuta el siguiente bloque de comandos en tu terminal:

```bash
# Clonar el proyecto
git clone [https://github.com/Alejans/orders-service.git](https://github.com/Alejans/orders-service.git)
cd orders-service

# NOTA: Antes de continuar, configura tu usuario y contraseña de DB en:
# src/main/resources/application.properties

# Compilar e instalar dependencias
mvn clean install

# Ejecutar el microservicio
mvn spring-boot:run
📑 API Endpoints
Autenticación
POST /api/v1/auth/login

JSON
{
  "username": "admin",
  "password": "admin"
}
Gestión de Pedidos
POST /api/v1/orders - Crear un nuevo pedido.

GET /api/v1/orders/{id} - Obtener pedido por ID.

GET /api/v1/orders?userId={userId} - Pedidos por usuario.

GET /api/v1/orders/status/{status} - Pedidos por estado (PAID, CREATED, etc).

PUT /api/v1/orders/{id}/status?status={s} - Actualizar estado (Solo ADMIN).

Seguridad: Incluir encabezado Authorization: Bearer {token} en cada petición.

📐 Arquitectura Hexagonal
Dominio: Modelos (Order, OrderItem), Eventos y Máquina de estados.

Aplicación: Casos de uso (OrderService) y puertos de entrada/salida.

Adaptadores: * Entrada: REST Controllers, Event Handlers.

Salida: JPA Repositories, Event Publishers.

🤝 Contribución
Haz un Fork del proyecto.

Crea una rama: git checkout -b feature/amazing-feature.

Haz Commit: git commit -m 'Add some amazing feature'.

Haz Push: git push origin feature/amazing-feature.
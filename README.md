# E-commerce Orders Microservice

Un microservicio de gestión de pedidos para una plataforma de e-commerce de alto tráfico, implementando arquitectura hexagonal con Spring Boot.

## Características

- Gestión completa del ciclo de vida de pedidos
- Validación y reserva de inventario en tiempo real
- Manejo de concurrencia con bloqueos optimistas
- Autenticación y autorización con JWT
- API REST versionada
- Notificaciones asíncronas para cambios de estado

## Requisitos

- Java 17 o superior
- Maven 3.6.3 o superior
- PostgreSQL 13 o superior

## Configuración

1. Clonar el repositorio:
git clone https://github.com/tuusuario/orders-service.gitOpens in a new window; external.
cd orders-service
2. Configurar la base de datos:
- Crear una base de datos PostgreSQL llamada `ecommerce_orders`
- Actualizar `src/main/resources/application.properties` con las credenciales correctas
3. Compilar el proyecto:
mvn clean install
4. Ejecutar la aplicación:
mvn spring-boot:run

## API Endpoints

### Autenticación

- `POST /api/v1/auth/login`: Obtener token JWT

### Pedidos

- `POST /api/v1/orders`: Crear un nuevo pedido
- `GET /api/v1/orders/{id}`: Obtener pedido por ID
- `GET /api/v1/orders?userId={userId}`: Obtener pedidos por usuario
- `GET /api/v1/orders/status/{status}`: Obtener pedidos por estado
- `PUT /api/v1/orders/{id}/status?status={status}`: Actualizar estado del pedido

## Seguridad

La API está protegida con autenticación JWT. Para acceder a los endpoints protegidos:

1. Obtener token JWT usando el endpoint de login
2. Incluir el token en el encabezado de las solicitudes:
Authorization: Bearer {token}
## Roles y Permisos

- **USER**: Puede crear pedidos y ver sus propios pedidos
- **ADMIN**: Puede realizar todas las operaciones, incluida la actualización de estados y consulta de todos los pedidos

## Pruebas

Para ejecutar las pruebas:
mvn test

## Arquitectura

Este proyecto implementa una arquitectura hexagonal (puertos y adaptadores) con las siguientes capas:

- **Dominio**: Entidades y lógica de negocio
- **Aplicación**: Casos de uso e interfaces de puertos
- **Adaptadores**: Implementaciones concretas (REST, persistencia, etc.)

Diagrama de Arquitectura
plaintext
Copy
+----------------------------------+
|         Cliente (Frontend)       |
+----------------------------------+
              |
              | HTTP/REST
              v
+----------------------------------+
|     Orders Microservice          |
|                                  |
| +------------------------------+ |
| |      Adaptadores de Entrada  | |
| | (Controllers, Event Handlers)| |
| +------------------------------+ |
|              |                   |
|              v                   |
| +------------------------------+ |
| |      Capa de Aplicación      | |
| |     (Services, Use Cases)    | |
| +------------------------------+ |
|              |                   |
|              v                   |
| +------------------------------+ |
| |       Capa de Dominio        | |
| |  (Entities, Domain Logic)    | |
| +------------------------------+ |
|              |                   |
|              v                   |
| +------------------------------+ |
| |    Adaptadores de Salida     | |
| |(Repositories, Event Publishers)|
| +------------------------------+ |
+----------------------------------+
       |                |
       v                v
+-------------+  +-------------+
| Base de     |  | Sistemas    |
| Datos       |  | Externos    |
+-------------+  +-------------+
Diagrama de Estados de Pedido

+----------+     +-----------------+     +------+
| CREATED  | --> | PAYMENT_PENDING | --> | PAID |
+----------+     +-----------------+     +------+
     |                   |                  |
     v                   v                  v
+----------+     +-----------------+     +----------+
| CANCELLED| <-- | CANCELLED       | <-- | CANCELLED|
+----------+     +-----------------+     +----------+
                                           |
                                           v
                                      +------------+
                                      | PROCESSING |
                                      +------------+
                                           |
                                           v
                                      +------------+     +------------+
                                      | SHIPPED    | --> | DELIVERED  |
                                      +------------+     +------------+
                                           |
                                           v
                                      +------------+
                                      | CANCELLED  |
                                      +------------+
Decisiones de Diseño
Arquitectura Hexagonal
Se eligió una arquitectura hexagonal para:

Aislar la lógica de negocio de los detalles técnicos
Facilitar las pruebas unitarias
Permitir cambios en la infraestructura sin afectar el dominio
Mejorar la mantenibilidad a largo plazo
Manejo de Concurrencia
Para gestionar la alta concurrencia se implementaron:

Bloqueo optimista con versionado de entidades
Transacciones para garantizar consistencia
Eventos de dominio para procesamiento asíncrono
Seguridad
La seguridad se implementó mediante:

Tokens JWT para autenticación stateless
Autorización basada en roles
Validación de entradas y salidas
Monitoreo y Observabilidad
Logs estructurados con niveles apropiados
Información de contexto en cada operación
Métricas de rendimiento y tasas de error
Mejoras Futuras
Implementación de Circuit Breaker para mejorar la resiliencia
Caché distribuida para mejorar el rendimiento
Implementación de CQRS para separar lecturas y escrituras
Monitoreo avanzado con Prometheus y Grafana
Contribución
Fork del repositorio
Crear una rama para tu característica (git checkout -b feature/amazing-feature)
Commit de tus cambios (git commit -m 'Add some amazing feature')
Push a la rama (git push origin feature/amazing-feature)
Abrir un Pull Request


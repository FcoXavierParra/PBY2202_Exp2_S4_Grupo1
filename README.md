# MiniMarket Plus — Pruebas unitarias con JUnit, Mockito y JaCoCo

Actividad **Formativa Semana 4** — Desarrollo Backend II (PBY2202) · Grupo 1.
*"Configurando y diseñando pruebas unitarias en microservicios con JUnit"*.

Sobre el backend de MiniMarket Plus (Spring Boot 3.4 + Spring Security/JWT, construido en semanas previas) se configura el entorno de pruebas unitarias y se diseñan pruebas para las funcionalidades de **usuarios** y **ventas**, simulando dependencias con Mockito y midiendo cobertura con JaCoCo.

## Stack
- Java 17 · Spring Boot 3.4.1
- JUnit 5 (Jupiter) · Mockito · AssertJ (vía `spring-boot-starter-test`)
- JaCoCo 0.8.12 (cobertura de código)
- Spring Security · Spring Data JPA · H2 (en memoria)

## Cómo ejecutar las pruebas
```bash
./mvnw clean verify
```
- Ejecuta las 28 pruebas unitarias.
- Genera el reporte de cobertura en `target/site/jacoco/index.html`.
- Aplica la puerta de calidad: falla si la cobertura de líneas de `UsuarioServiceImpl` o `VentaServiceImpl` baja del **80%**.

Para levantar la aplicación: `./mvnw spring-boot:run` (queda en `http://localhost:8080`, consola H2 en `/h2-console`).

## Qué se prueba

### Usuario — [`UsuarioServiceTest`](src/test/java/com/minimarket/service/UsuarioServiceTest.java)
- Validación de datos completos (nombre, apellido, email, dirección).
- Acceso según rol (`tieneRol`).
- Cifrado de contraseña y consultas delegadas (mocks de `UsuarioRepository` y `PasswordEncoder`).

### Venta — [`VentaServiceTest`](src/test/java/com/minimarket/service/VentaServiceTest.java)
- Cálculo correcto del total (`calcularTotal`).
- Registro solo con stock suficiente (suficiente / insuficiente / exacto).
- Relaciones Venta–Usuario y Venta–DetalleVenta–Producto.
- Simulación de dependencias con `@Mock` / `@InjectMocks` (Mockito).

## Cobertura alcanzada (funcionalidades de usuarios y ventas)
| Clase | Líneas | Instrucciones |
|-------|--------|---------------|
| `UsuarioServiceImpl` | 95,5% | 98,1% |
| `VentaServiceImpl` | 94,1% | 93,5% |

> El caso exige ≥80% sobre las funcionalidades de **usuarios y ventas**, no sobre todo el proyecto. El total global del reporte es menor porque incluye controladores, seguridad y los demás servicios CRUD que no forman parte de esta actividad.

## Usuarios de prueba (sembrados al arrancar)
Contraseña para todos: `password123`

| Usuario | Rol |
|---------|-----|
| `gerente` | ROLE_GERENTE |
| `empleado1` | ROLE_EMPLEADO |
| `cliente1` | ROLE_CLIENTE |

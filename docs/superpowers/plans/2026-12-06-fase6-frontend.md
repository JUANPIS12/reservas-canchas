# Fase 6 — Frontend (Thymeleaf) · Plan

**Objetivo:** aplicación web en el puerto 8080 (contenedor `rc-frontend`) que consume SOLO el API Gateway.

## Decisiones
- Spring Boot 4.2 + Thymeleaf + Bootstrap 5.3 (CDN) + Bootstrap Icons.
- `ApiClient` (RestClient) es el único punto de contacto con el backend (`GATEWAY_URL`, por defecto `http://localhost:8070`). Convierte los errores HTTP en `ApiException` con el `mensaje` y los `errores` de cada microservicio, que se muestran en pantalla.
- Sesión con `HttpSession` tras `POST /api/usuarios/login`. `SesionInterceptor` exige sesión y restringe a ADMIN: `/usuarios/**`, crear/editar/eliminar canchas, editar/eliminar reservas y eliminar pagos.
- Cliente: ve sus reservas y pagos, reserva a su nombre, cancela sus reservas y paga sus reservas pendientes. Admin: todo.
- Requisitos del enunciado: **menú de navegación** (navbar), **listados** (canchas, reservas, pagos, usuarios) y **formularios de registro** (registro público, usuario, cancha, reserva, pago).

## Pantallas
`/login`, `/registro`, `/` (inicio con indicadores y próximas reservas), `/canchas`, `/canchas/nueva`, `/reservas`, `/reservas/nueva`, `/pagos`, `/pagos/nuevo`, `/usuarios`, `/usuarios/nuevo`.

## Verificación
- `SeguridadTest`: sin sesión → `/login`; cliente no entra a `/usuarios` ni edita canchas; admin sí.
- Manual con `docker compose up --build`: login admin, crear reserva, intentar horario ocupado (mensaje 409), pagar y ver CONFIRMADA.

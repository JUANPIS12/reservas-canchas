# Fase 3 — reservas-service · Plan de implementación

**Objetivo:** microservicio `reservas-service` (puerto 8083) con CRUD de reservas y pagos, llaves foráneas reales a `usuarios` y `canchas`, regla de no cruce de horarios y comunicación REST con `canchas-service`.

**Spec:** `docs/superpowers/specs/2026-12-06-reservas-canchas-design.md` (secciones 5, 6 y 7)

## Decisiones

- `Usuario` y `Cancha` se mapean como entidades **@Immutable** (solo lectura) para que `reservas.usuario_id`, `reservas.cancha_id`, `pagos.usuario_id` y `pagos.reserva_id` sean FK reales con `@ManyToOne`.
- El precio por hora y si la cancha está activa se piden a `canchas-service` con `RestClient` (`canchas.url`, por defecto `http://localhost:8082`). En Docker: `http://canchas-service:8082`. La llamada es directa entre servicios (el gateway es la puerta de entrada del frontend).
- Si `canchas-service` no responde → 503 (punto natural para un Circuit Breaker opcional).
- Horario de atención configurable: `reservas.hora-apertura=06:00`, `reservas.hora-cierre=23:00`; solo horas completas; no fechas pasadas al crear.
- Cruce: misma cancha y fecha, estado ≠ CANCELADA, `inicio < finOtra && fin > inicioOtra` (horas pegadas no se cruzan).
- Pagos: no pueden exceder el saldo; el pago que completa el total pasa la reserva a CONFIRMADA; borrar un pago de una reserva confirmada la devuelve a PENDIENTE; no se paga una reserva CANCELADA.
- Borrar una reserva borra sus pagos. Borrar un usuario o cancha con reservas → 409 (handler de `DataIntegrityViolationException` en usuarios y canchas).

## Tareas

1. Proyecto base (copia de canchas-service) + properties · `chore(reservas): proyecto base`
2. Entidades `Usuario`/`Cancha` (solo lectura), `Reserva`, `Pago`, enums y repositorios (`existeCruce`, `totalPagado`) + `ReservaRepositoryTest` · `feat(reservas): entidades con llaves foráneas y repositorios`
3. `CanchaClient`, DTOs, excepciones, `ReservaService`, `PagoService` + tests · `feat(reservas): reglas de negocio y comunicación con canchas-service`
4. Controladores + `GlobalExceptionHandler` + tests + colección Postman · `feat(reservas): API REST de reservas y pagos`
5. 409 al borrar usuario/cancha con reservas · `fix: 409 al borrar usuario o cancha con reservas`

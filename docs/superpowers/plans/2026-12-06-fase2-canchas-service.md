# Fase 2 — canchas-service · Plan de implementación

> **Para agentes:** SUB-SKILL REQUERIDA: usar superpowers:executing-plans. Los pasos usan casillas (`- [ ]`).

**Objetivo:** microservicio `canchas-service` (puerto 8082) con CRUD completo de canchas, mismo patrón que `usuarios-service`.

**Arquitectura:** `controller → service → repository → entity` + `dto` (records) + `exception` (`@RestControllerAdvice`). Escribe solo en la tabla `canchas` de la BD compartida `reservas_canchas`.

**Stack:** igual a la Fase 1 (Spring Boot 4.2.0, Java 21, Web MVC, Data JPA, Validation, PostgreSQL, H2 en tests). Sin `spring-security-crypto`.

**Spec:** `docs/superpowers/specs/2026-12-06-reservas-canchas-design.md` (secciones 6 y 7)

## Restricciones globales

- Paquete base `co.edu.univalle.canchas`. Puerto `8082`. BD local `localhost:5433`.
- Tabla `canchas`: `id, nombre (UNIQUE), tipo (FUTBOL_5|MICROFUTBOL|VOLEIBOL), precio_hora (NUMERIC(10,2)), descripcion, activa (boolean, default true)`.
- Endpoints: `GET/POST /canchas`, `GET/PUT/DELETE /canchas/{id}`; `GET /canchas?activa=true` filtra solo activas (lo usará el frontend al reservar).
- `precio_hora` > 0 (`@DecimalMin(value="0", inclusive=false)`), `BigDecimal`.

## Foco de revisión

1. `precioHora` negativo, cero o como texto → 400, no 500.
2. Dos canchas con el mismo nombre (sin importar mayúsculas/espacios) → 409.
3. `tipo` inválido en el JSON → 400 con mensaje de valores permitidos.
4. Crear sin `activa` → queda `true` por defecto.
5. GET/PUT/DELETE de id inexistente → 404.

---

### Tarea 1: Proyecto base (Initializr: Spring Web, Spring Data JPA, PostgreSQL Driver, Validation, H2) + `application.properties` (puerto 8082) + test H2 · commit `chore(canchas): proyecto base`
### Tarea 2: `TipoCancha`, `Cancha`, `CanchaRepository` (`existsByNombreIgnoreCase`, `existsByNombreIgnoreCaseAndIdNot`, `findByActivaTrue`) + `CanchaRepositoryTest` · commit `feat(canchas): entidad y repositorio`
### Tarea 3: DTOs `CanchaRequest`/`CanchaResponse`, excepciones, `CanchaService` + `CanchaServiceTest` · commit `feat(canchas): servicio CRUD`
### Tarea 4: `CanchaController` + `GlobalExceptionHandler` + `CanchaControllerTest` · commit `feat(canchas): API REST`
### Tarea 5: colección Postman `docs/postman/canchas.postman_collection.json`, captura, push, PR → `develop`

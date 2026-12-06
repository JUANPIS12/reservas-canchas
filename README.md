# Reservas de Canchas Deportivas

Aplicación web basada en microservicios para gestionar la reserva de canchas de un complejo deportivo de Tuluá.

**Proyecto Final — Desarrollo de Software III**<br>
Universidad del Valle, Sede Tuluá · Tecnología en Sistemas<br>
Docente: Mg(c). Juan Pablo Pinillos Reina

## Integrantes

- Juan Pablo Osorio — 2380562-2724
- Jhoan Manuel Londoño — 2380688-2724

## Arquitectura

| Componente | Puerto | Descripción |
|---|---|---|
| `frontend` | 8080 | Interfaz web (Thymeleaf + Bootstrap) |
| `api-gateway` | 8070 | Spring Cloud Gateway, punto de entrada `/api/**` |
| `usuarios-service` | 8081 | Usuarios y autenticación |
| `canchas-service` | 8082 | Canchas (dominio principal) |
| `reservas-service` | 8083 | Reservas y pagos |
| `postgres` | 5432 | Base de datos PostgreSQL 16 |

## Tecnologías

Java 21 · Spring Boot 3 · Spring Web · Spring Data JPA · Spring Cloud Gateway · Thymeleaf · PostgreSQL · Docker · Docker Compose

## Cómo ejecutar

Requisitos: Docker Desktop.

```bash
docker compose up --build
```

Luego abrir http://localhost:8080

## Documentación

- Diseño: [`docs/superpowers/specs/2026-12-06-reservas-canchas-design.md`](docs/superpowers/specs/2026-12-06-reservas-canchas-design.md)

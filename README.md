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

Requisito: **Docker Desktop** abierto.

```bash
docker compose up --build
```

La primera vez tarda unos minutos (descarga imágenes y compila los 4 proyectos).
Cuando terminen de arrancar, todo el API queda disponible en el gateway:

| Recurso | URL |
|---|---|
| Usuarios | http://localhost:8070/api/usuarios |
| Canchas | http://localhost:8070/api/canchas |
| Reservas | http://localhost:8070/api/reservas |
| Pagos | http://localhost:8070/api/pagos |

Comandos útiles:

```bash
docker compose ps          # ver el estado de los contenedores
docker compose logs -f     # ver los logs
docker compose down        # detener todo
docker compose down -v     # detener y borrar la BD (vuelve a cargar los datos iniciales)
```

### Datos iniciales (`database/init.sql`)

| Usuario | Contraseña | Rol |
|---|---|---|
| admin@canchas.com | admin123 | ADMIN |
| carlos@mail.com / laura@mail.com / andres@mail.com | cliente123 | CLIENTE |

Además: 4 canchas (una inactiva), 5 reservas y 3 pagos.

### Desarrollo local (sin Docker para los servicios)

```bash
docker run -d --name pg-reservas -e POSTGRES_DB=reservas_canchas -e POSTGRES_PASSWORD=postgres -p 5433:5432 postgres:16
cd usuarios-service && ./mvnw spring-boot:run     # repetir en canchas-service, reservas-service y api-gateway
```

## Documentación

- **Documento del proyecto (PDF):** [`docs/Proyecto_Final_Reservas_Canchas.pdf`](docs/Proyecto_Final_Reservas_Canchas.pdf)
- Aplicación web: http://localhost:8080 (después de `docker compose up --build`)

- Colecciones de Postman: [`docs/postman/`](docs/postman/)
- Capturas: [`docs/capturas/`](docs/capturas/)
- Diseño: [`docs/superpowers/specs/2026-12-06-reservas-canchas-design.md`](docs/superpowers/specs/2026-12-06-reservas-canchas-design.md)

# Fase 5 — Docker y docker-compose · Plan

**Objetivo:** `docker compose up --build` levanta todo el sistema (PostgreSQL + 3 microservicios + gateway) con datos iniciales.

## Decisiones
- Dockerfile multi-etapa por servicio: `maven:3.9-eclipse-temurin-21` compila (`-Dmaven.test.skip=true`, caché de `~/.m2`), `eclipse-temurin:21-jre` ejecuta.
- `database/init.sql` crea las 4 tablas con FKs y CHECKs nombrados (`fk_reservas_usuario`, `fk_reservas_cancha`, `fk_pagos_reserva`, `fk_pagos_usuario`) e inserta datos (contraseñas BCrypt vía `pgcrypto`). En Docker `SPRING_JPA_HIBERNATE_DDL_AUTO=none`: el script es la fuente de verdad del esquema.
- Fechas de las reservas de ejemplo relativas a `CURRENT_DATE` (siempre hay reservas próximas para la demo).
- PostgreSQL no publica puerto al host (evita choque con el PostgreSQL de Windows y con `pg-reservas` de desarrollo). Se publica 8081-8083 (pruebas por servicio) y 8070 (gateway).
- Red `reservas-net`; los servicios se llaman por nombre de contenedor (`http://canchas-service:8082`).
- `TZ=America/Bogota` en todos los contenedores para que "hoy" coincida con Colombia.

## Verificación
1. `docker compose up --build -d` → `docker compose ps` muestra 5 contenedores `running`/`healthy`.
2. Postman `gateway.postman_collection.json` → todo en verde.
3. `GET /api/canchas` devuelve las 4 canchas del init.sql.
4. `psql \d reservas` muestra las llaves foráneas.

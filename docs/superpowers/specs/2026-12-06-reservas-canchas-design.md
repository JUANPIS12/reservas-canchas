# Diseño — Sistema de Reservas de Canchas Deportivas

**Materia:** Desarrollo de Software III — Universidad del Valle, Sede Tuluá
**Docente:** Mg(c). Juan Pablo Pinillos Reina
**Integrantes:**
- Juan Pablo Osorio — 2380562-2724
- Jhoan Manuel Londoño — 2380688-2724

**Fecha:** 2026-12-06

---

## 1. Intención (el porqué)

Un complejo deportivo de Tuluá alquila canchas (fútbol 5, microfútbol, voleibol) por horas. Hoy las reservas se hacen por WhatsApp o llamada: se cruzan horarios, no hay registro de pagos y el administrador no sabe qué canchas están libres.

La aplicación permite a los clientes reservar una cancha en un horario libre y al administrador gestionar canchas, reservas y pagos.

El objetivo académico es cumplir el 100 % de la rúbrica del Proyecto Final (5.0) con un sistema que arranque completo con `docker-compose up`.

## 2. Metas, no-metas y anti-metas

**Metas**
- 3 microservicios Spring Boot + API Gateway, cada uno en su contenedor.
- 4 tablas con relaciones JPA reales (FK en base de datos).
- CRUD completo en usuarios, canchas y reservas (3 de 4 entidades; pagos también si da el tiempo).
- Frontend con menú de navegación, listados y formularios de registro.
- Regla de negocio visible: no se permite reservar una cancha en un horario que se cruza con otra reserva activa.
- Datos iniciales cargados automáticamente.
- Repositorio en GitHub con historial de commits de ambos integrantes.

**No-metas** (no se harán)
- Pasarela de pagos real (el pago se registra manualmente).
- App móvil, notificaciones por correo/WhatsApp.
- Despliegue en la nube.

**Anti-metas** (sería un fracaso aunque "funcione")
- Que `docker-compose up` falle en el computador del profe.
- Un "microservicio" que en realidad es un monolito con todo junto.
- Un repo con un solo commit gigante al final (el profe debe ver el avance paso a paso).

## 3. Restricciones (del enunciado)

- Java + Spring Boot, Spring Web, Spring Data JPA.
- MySQL o PostgreSQL.
- Thymeleaf o React/Vue/Angular.
- Dockerfile por microservicio + `docker-compose.yml`.
- Patrón API Gateway obligatorio; DTO + Service + Repository obligatorio.
- Entrega: repo GitHub, PDF del documento, capturas.

## 4. Enfoques considerados

| Enfoque | Ventaja | Desventaja | Decisión |
|---|---|---|---|
| **A. Una base PostgreSQL compartida**, cada servicio dueño (escritura) de sus tablas | FK reales y relaciones `@ManyToOne` entre reservas, usuarios y canchas → cumple literal la rúbrica de JPA | Microservicios "menos puros" (acoplados por la BD) | ✅ **Elegido** por los integrantes |
| B. Una base por servicio, IDs sueltos + validación por REST | Arquitectura de microservicios "de libro" | La tabla C ya no tiene FK reales a A y B → riesgo en 1.0 de JPA | ❌ |

La decisión A se justificará en el documento PDF (sección 5/6) como un trade-off consciente.

## 5. Arquitectura

```
                 ┌──────────────────────┐
  Navegador ───▶ │   frontend (Thymeleaf)│  :8080
                 └──────────┬───────────┘
                            │ HTTP (RestClient)
                 ┌──────────▼───────────┐
                 │  api-gateway          │  :8070  (Spring Cloud Gateway)
                 └───┬────────┬────────┬─┘
        /api/usuarios│ /api/canchas  │/api/reservas, /api/pagos
           ┌─────────▼┐ ┌─────▼─────┐ ┌▼──────────────┐
           │usuarios- │ │canchas-   │ │reservas-      │
           │service   │ │service    │ │service        │
           │  :8081   │ │  :8082    │ │  :8083        │
           └────┬─────┘ └─────┬─────┘ └──────┬────────┘
                └─────────────┼──────────────┘
                       ┌──────▼──────┐
                       │ PostgreSQL  │ :5432  (BD: reservas_canchas)
                       └─────────────┘
```

**Contenedores (6):** `postgres`, `usuarios-service`, `canchas-service`, `reservas-service`, `api-gateway`, `frontend`.

**Comunicación:**
- El frontend solo habla con el gateway (nunca directo a un servicio).
- `reservas-service` llama por REST a `canchas-service` (vía gateway) para consultar el precio por hora y calcular el valor total de la reserva → demuestra comunicación entre microservicios.
- Dentro de Docker, los servicios se llaman por nombre de contenedor (`http://canchas-service:8082`).

**Dueños de tablas (escritura):**

| Servicio | Escribe en | Lee (solo lectura, para las FK) |
|---|---|---|
| usuarios-service | `usuarios` | — |
| canchas-service | `canchas` | — |
| reservas-service | `reservas`, `pagos` | `usuarios`, `canchas` |

## 6. Modelo de datos

```
usuarios (A)                canchas (B)
───────────                 ───────────
id PK                       id PK
nombre                      nombre
email UNIQUE                tipo  (FUTBOL_5 | MICROFUTBOL | VOLEIBOL)
telefono                    precio_hora
password (hash BCrypt)      descripcion
rol (ADMIN | CLIENTE)       activa (boolean)
creado_en

reservas (C)                              pagos (D)
────────────                              ─────────
id PK                                     id PK
usuario_id FK → usuarios.id               reserva_id FK → reservas.id
cancha_id  FK → canchas.id                usuario_id FK → usuarios.id
fecha                                     valor
hora_inicio                               metodo (EFECTIVO | NEQUI | TARJETA)
hora_fin                                  fecha_pago
valor_total
estado (PENDIENTE | CONFIRMADA | CANCELADA)
creado_en
```

**Relaciones JPA**
- `Reserva` → `@ManyToOne Usuario`, `@ManyToOne Cancha`
- `Pago` → `@ManyToOne Reserva`, `@ManyToOne Usuario`
- En `reservas-service`, `Usuario` y `Cancha` se mapean como entidades de solo lectura (`@Immutable`).

**Reglas de negocio**
- `hora_fin` > `hora_inicio`; reservas en bloques de hora completa entre 06:00 y 23:00.
- No se puede crear/editar una reserva que se cruce con otra reserva no cancelada de la misma cancha y fecha → HTTP 409.
- `valor_total` = horas × `precio_hora` de la cancha.
- No se puede reservar una cancha con `activa = false`.

**Esquema y datos iniciales:** Hibernate crea las tablas (`ddl-auto=update`) y un `init.sql` montado en el contenedor de PostgreSQL (o `data.sql`) inserta datos de ejemplo: 1 admin, 3 clientes, 4 canchas, 5 reservas, 3 pagos.

## 7. API REST (vía gateway, prefijo `/api`)

| Recurso | Endpoints |
|---|---|
| Usuarios | `GET/POST /usuarios`, `GET/PUT/DELETE /usuarios/{id}`, `POST /usuarios/login` |
| Canchas | `GET/POST /canchas`, `GET/PUT/DELETE /canchas/{id}` |
| Reservas | `GET/POST /reservas`, `GET/PUT/DELETE /reservas/{id}`, `GET /reservas?canchaId=&fecha=` |
| Pagos | `GET/POST /pagos`, `GET/DELETE /pagos/{id}` |

Cada servicio sigue la estructura de paquetes:
`controller` → `service` → `repository` → `entity`, con `dto` (request/response) y `exception` (manejador global con `@RestControllerAdvice`). Validación con `jakarta.validation`.

**Autenticación (alcance académico):** registro con contraseña cifrada en BCrypt y endpoint de login que valida credenciales. El frontend guarda el usuario en sesión (HttpSession) y muestra opciones según el rol. No se implementa JWT salvo que sobre tiempo.

## 8. Frontend (Thymeleaf)

- Menú de navegación: Inicio · Canchas · Reservas · Pagos · Usuarios · Iniciar sesión/Salir.
- Por cada entidad: página de **listado** (tabla con editar/eliminar) y **formulario** de registro/edición.
- Estilos con Bootstrap 5 (CDN).
- Mensajes de error visibles (ej. "La cancha ya está reservada en ese horario").

## 9. Stack y versiones

- Java 21, Spring Boot 3.x, Maven.
- Spring Web, Spring Data JPA, Validation, Spring Cloud Gateway, Thymeleaf.
- PostgreSQL 16.
- Docker + Docker Compose; imágenes multi-stage (Maven build → JRE 21).
- Opcional para subir nota (al final, si hay tiempo): Eureka (Service Discovery) y/o Resilience4j (Circuit Breaker) en la llamada reservas → canchas.

## 10. Repositorio y trabajo en pareja

**Estructura (monorepo):**
```
reservas-canchas/
├── usuarios-service/
├── canchas-service/
├── reservas-service/
├── api-gateway/
├── frontend/
├── database/init.sql
├── docs/            (documento, diagramas, capturas)
├── docker-compose.yml
├── .gitignore
└── README.md
```

**Flujo Git:**
- `main`: solo código que funciona (entregable).
- `develop`: integración.
- Ramas por tarea: `feature/usuarios-crud`, `feature/gateway`, etc. → Pull Request a `develop` (se fusiona al terminar cada tarea) → al final merge a `main`.
- Commits pequeños con mensajes claros en español (`feat: CRUD de canchas`, `fix: validar cruce de horarios`).

**Reparto:** por ahora un solo integrante desarrolla todo. El compañero se agrega como colaborador del repositorio en GitHub, de modo que si sube algo lo haga con su propia rama y Pull Request.

## 12. Verificación contra el enunciado

| Requisito del profe | Cómo se cumple |
|---|---|
| Spring Boot + microservicios | 3 servicios Spring Boot independientes |
| API Gateway (obligatorio) | `api-gateway` con Spring Cloud Gateway |
| Service Discovery (opcional) | Eureka al final, si hay tiempo |
| DTO + Service + Repository | Estructura de paquetes de cada servicio (sección 7) |
| Spring Web, Spring Data JPA | Usados en los 3 servicios |
| MySQL o PostgreSQL | PostgreSQL 16 |
| Thymeleaf o React/Vue/Angular | Thymeleaf |
| Docker + Git/GitHub | Dockerfile por servicio, docker-compose, repo en GitHub |
| Servicio principal (dominio) | `canchas-service` |
| Servicio de usuarios/autenticación | `usuarios-service` (registro + login) |
| Servicio de entidad secundaria | `reservas-service` (reservas + pagos) |
| Cada microservicio en contenedor separado | 6 contenedores en docker-compose |
| Tabla A (principal) | `usuarios` |
| Tabla B (principal) | `canchas` |
| Tabla C (FK a A y B) | `reservas` → `usuarios`, `canchas` |
| Tabla D (FK a A o B) | `pagos` → `usuarios` (A) y `reservas` |
| API REST 100 % funcional | Endpoints de la sección 7 |
| CRUD completo en 3 de 4 entidades | Usuarios, canchas y reservas (pagos parcial) |
| Front: listado, formulario, menú | Sección 8 |
| Dockerfile por microservicio | Uno por servicio + gateway + frontend |
| Todo con `docker-compose up` | Criterio de "terminado" del proyecto |
| Script .sql o data.sql | `database/init.sql` |
| PDF con 7 secciones + capturas | Carpeta `docs/`, se redacta al final |

## 11. Lo que queda a criterio del constructor

- Nombres exactos de clases y paquetes (base sugerida: `co.edu.univalle.reservas`).
- Diseño visual del frontend dentro de Bootstrap.
- Contenido exacto de los datos de ejemplo.
- Si `pagos` tiene PUT (no es obligatorio: ya hay 3 CRUD completos).

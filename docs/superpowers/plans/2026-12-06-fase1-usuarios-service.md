# Fase 1 — usuarios-service · Plan de implementación

> **Para agentes:** SUB-SKILL REQUERIDA: usar superpowers:executing-plans para ejecutar este plan tarea por tarea. Los pasos usan casillas (`- [ ]`).

**Objetivo:** microservicio `usuarios-service` (puerto 8081) con CRUD de usuarios, registro con contraseña BCrypt y login, probado con tests y Postman.

**Arquitectura:** Spring Boot en capas `controller → service → repository → entity`, con `dto` (records) y `exception` (`@RestControllerAdvice`). Escribe solo en la tabla `usuarios` de la BD compartida `reservas_canchas`.

**Stack:** Java 21 (compilado con JDK 25 local) · Spring Boot (versión estable que ofrezca start.spring.io) · Spring Web · Spring Data JPA · Validation · PostgreSQL Driver · H2 (solo tests) · `spring-security-crypto` (solo BCrypt).

**Spec:** `docs/superpowers/specs/2026-12-06-reservas-canchas-design.md` (secciones 6 y 7)

## Restricciones globales

- Paquete base: `co.edu.univalle.usuarios`. Puerto: `8081`.
- Tabla `usuarios`: `id, nombre, email (UNIQUE), telefono, password (BCrypt), rol (ADMIN|CLIENTE), creado_en`.
- Endpoints: `GET/POST /usuarios`, `GET/PUT/DELETE /usuarios/{id}`, `POST /usuarios/login`.
- La contraseña **nunca** sale en una respuesta.
- Sin Lombok: entidades con getters/setters, DTOs como `record`.
- Rama: `feature/usuarios-service` → PR a `develop`.

## Foco de revisión

1. Actualizar un usuario con el email de **otro** usuario → 409, no 500 por violación de UNIQUE.
2. Email con mayúsculas/espacios (`" Ana@Mail.com "`) → se guarda y se busca como `ana@mail.com`; el login funciona igual.
3. `rol` inválido en el JSON (`"SUPER"`) → 400 con mensaje claro, no 500.
4. PUT sin `password` → conserva la contraseña anterior (no la borra ni la deja en null).
5. GET/PUT/DELETE de un id inexistente → 404 con cuerpo `ErrorResponse`.

---

### Tarea 1: Proyecto base y conexión a PostgreSQL

**Archivos:**
- Crear (start.spring.io): `usuarios-service/` completo (`pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/`, `src/`)
- Modificar: `usuarios-service/pom.xml` (agregar `spring-security-crypto` y `h2` scope test)
- Crear: `usuarios-service/src/main/resources/application.yml` (borrar `application.properties`)
- Crear: `usuarios-service/src/test/resources/application.yml` (H2 en memoria)

- [ ] **Paso 1:** Generar en start.spring.io: Maven · Java · Group `co.edu.univalle` · Artifact `usuarios-service` · Package `co.edu.univalle.usuarios` · Jar · Java 21 · dependencias Spring Web, Spring Data JPA, PostgreSQL Driver, Validation, H2 Database. Descomprimir dentro del repo.
- [ ] **Paso 2:** `application.yml`: puerto 8081; datasource por variables con valores por defecto `DB_URL=jdbc:postgresql://localhost:5432/reservas_canchas`, `DB_USER=postgres`, `DB_PASSWORD=postgres`; `ddl-auto: update`.
- [ ] **Paso 3:** Levantar Postgres local: `docker run -d --name pg-reservas -e POSTGRES_DB=reservas_canchas -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres:16`
- [ ] **Paso 4:** `mvnw.cmd test` → BUILD SUCCESS (test `contextLoads` con H2). `mvnw.cmd spring-boot:run` → log "Tomcat started on port 8081".
- [ ] **Paso 5:** Commit `chore(usuarios): proyecto base Spring Boot y configuración de BD`.

### Tarea 2: Entidad y repositorio

**Archivos:** `entity/Usuario.java`, `entity/Rol.java`, `repository/UsuarioRepository.java`, test `repository/UsuarioRepositoryTest.java`

**Interfaces producidas:**
- `enum Rol { ADMIN, CLIENTE }`
- `Usuario`: `Long id; String nombre; String email; String telefono; String password; Rol rol; LocalDateTime creadoEn` (`@PrePersist` asigna `creadoEn`), `@Enumerated(STRING)`, `email` `unique=true`.
- `UsuarioRepository extends JpaRepository<Usuario, Long>`: `Optional<Usuario> findByEmail(String email)`, `boolean existsByEmail(String email)`, `boolean existsByEmailAndIdNot(String email, Long id)`

- [ ] **Paso 1:** Test `@DataJpaTest`: `guardar_asignaCreadoEn` (creadoEn no null tras `save`), `existsByEmailAndIdNot_detectaOtroUsuario` (true para otro id, false para el mismo).
- [ ] **Paso 2:** `mvnw.cmd test` → falla (clases no existen).
- [ ] **Paso 3:** Implementar entidad, enum y repositorio.
- [ ] **Paso 4:** `mvnw.cmd test` → PASS.
- [ ] **Paso 5:** Commit `feat(usuarios): entidad Usuario y repositorio`.

### Tarea 3: DTOs, excepciones y servicio

**Archivos:** `dto/UsuarioCreateRequest.java`, `dto/UsuarioUpdateRequest.java`, `dto/UsuarioResponse.java`, `dto/LoginRequest.java`, `exception/RecursoNoEncontradoException.java`, `exception/ConflictoException.java`, `exception/CredencialesInvalidasException.java`, `service/UsuarioService.java`, `config/SeguridadConfig.java` (bean `PasswordEncoder` = `BCryptPasswordEncoder`), test `service/UsuarioServiceTest.java` (Mockito)

**Interfaces producidas:**
- `UsuarioCreateRequest(@NotBlank @Size(max=100) nombre, @NotBlank @Email email, @Size(max=20) telefono, @NotBlank @Size(min=6) password, @NotNull Rol rol)`
- `UsuarioUpdateRequest(@NotBlank nombre, @NotBlank @Email email, telefono, @Size(min=6) password /*opcional*/, @NotNull Rol rol)`
- `UsuarioResponse(Long id, String nombre, String email, String telefono, Rol rol, LocalDateTime creadoEn)` + `static UsuarioResponse from(Usuario)`
- `LoginRequest(@NotBlank @Email email, @NotBlank password)`
- `UsuarioService`: `List<UsuarioResponse> listar()`, `UsuarioResponse obtener(Long id)`, `UsuarioResponse crear(UsuarioCreateRequest)`, `UsuarioResponse actualizar(Long id, UsuarioUpdateRequest)`, `void eliminar(Long id)`, `UsuarioResponse login(LoginRequest)`
- Email normalizado con `email.trim().toLowerCase()` antes de buscar o guardar.

- [ ] **Paso 1:** Tests: `crear_cifraPassword` (guardado ≠ texto plano y `matches` true), `crear_emailDuplicado_lanzaConflicto`, `crear_normalizaEmail` (`" Ana@Mail.com "` → `ana@mail.com`), `actualizar_sinPassword_conservaAnterior`, `actualizar_emailDeOtro_lanzaConflicto`, `obtener_inexistente_lanzaNoEncontrado`, `login_passwordIncorrecto_lanzaCredencialesInvalidas`, `login_correcto_devuelveUsuario`.
- [ ] **Paso 2:** `mvnw.cmd test` → falla.
- [ ] **Paso 3:** Implementar DTOs, excepciones, config y servicio.
- [ ] **Paso 4:** `mvnw.cmd test` → PASS.
- [ ] **Paso 5:** Commit `feat(usuarios): servicio con CRUD, BCrypt y login`.

### Tarea 4: Controlador y manejo global de errores

**Archivos:** `controller/UsuarioController.java`, `exception/ErrorResponse.java`, `exception/GlobalExceptionHandler.java`, test `controller/UsuarioControllerTest.java` (`@WebMvcTest` + `@MockitoBean UsuarioService`)

**Interfaces producidas:**
- `ErrorResponse(LocalDateTime timestamp, int status, String mensaje, Map<String,String> errores)`
- Mapeo: `RecursoNoEncontrado→404`, `Conflicto→409`, `CredencialesInvalidas→401`, `MethodArgumentNotValid→400` (errores por campo), `HttpMessageNotReadable→400` ("JSON inválido o valor de rol no permitido").
- `POST /usuarios → 201` + `Location`; `DELETE → 204`; `POST /usuarios/login → 200`.

- [ ] **Paso 1:** Tests: `post_valido_201`, `post_emailInvalido_400_conErrorDeCampo`, `post_rolInvalido_400`, `get_inexistente_404`, `put_emailDuplicado_409`, `delete_204`, `login_incorrecto_401`, `respuesta_noIncluyePassword` (`jsonPath("$.password").doesNotExist()`).
- [ ] **Paso 2:** `mvnw.cmd test` → falla.
- [ ] **Paso 3:** Implementar controlador y handler.
- [ ] **Paso 4:** `mvnw.cmd test` → PASS.
- [ ] **Paso 5:** Commit `feat(usuarios): API REST y manejo global de errores`.

### Tarea 5: Prueba manual y Pull Request

- [ ] **Paso 1:** Con Postgres arriba, `mvnw.cmd spring-boot:run`; en Postman: POST crear → 201, GET lista, PUT, login OK/401, DELETE 204, GET borrado → 404. Guardar la colección en `docs/postman/usuarios.postman_collection.json`.
- [ ] **Paso 2:** Commit `docs(usuarios): colección de Postman`; `git push -u origin feature/usuarios-service`.
- [ ] **Paso 3:** En GitHub: PR `feature/usuarios-service → develop`, merge.

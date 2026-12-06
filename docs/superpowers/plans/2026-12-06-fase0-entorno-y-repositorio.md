# Fase 0 — Entorno, Git y GitHub · Plan de implementación

> **Para agentes:** SUB-SKILL REQUERIDA: usar superpowers:executing-plans para ejecutar este plan tarea por tarea. Los pasos usan casillas (`- [ ]`).

**Objetivo:** dejar el computador listo (Java, Maven, Docker, Git) y el repositorio `reservas-canchas` creado en GitHub con `main` y `develop`, el diseño y el plan versionados.

**Arquitectura:** monorepo; cada microservicio será una carpeta propia en fases siguientes. Aquí solo se crea el esqueleto del repositorio.

**Stack:** Windows 10/11 · PowerShell · Git · GitHub · JDK 21 · Maven (wrapper por servicio) · Docker Desktop (WSL 2).

**Spec:** `docs/superpowers/specs/2026-12-06-reservas-canchas-design.md`

## Restricciones globales

- Java 21, Spring Boot 3.x, PostgreSQL 16, Docker Compose v2.
- Repositorio en GitHub (obligatorio por el enunciado).
- Ramas: `main` (entregable), `develop` (integración), `feature/<tarea>`.
- Commits en español con prefijo: `feat:`, `fix:`, `docs:`, `chore:`.
- Carpeta local del proyecto: `%USERPROFILE%\Desktop\Proyecto desarrollo 3\reservas-canchas`.

## Foco de revisión

1. `java -version` muestra 17 en vez de 21 (varios JDK en `.jdks`) → `JAVA_HOME` debe apuntar al 21.
2. Docker Desktop instalado pero detenido → `docker info` falla; debe arrancarse antes de verificar.
3. Git sin `user.name`/`user.email` → los commits no se asocian a la cuenta de GitHub.
4. Push rechazado por autenticación → usar Git Credential Manager (login por navegador), no contraseña.
5. Archivos de IntelliJ (`.idea/`, `target/`) subidos al repo → el `.gitignore` debe excluirlos desde el primer commit.

---

## Hoja de ruta (planes siguientes, uno por fase)

| Fase | Entregable verificable |
|---|---|
| 0 | Entorno + repo en GitHub (este plan) |
| 1 | `usuarios-service`: CRUD + login, probado con Postman |
| 2 | `canchas-service`: CRUD |
| 3 | `reservas-service`: CRUD reservas + pagos, regla de cruce de horarios, llamada a canchas |
| 4 | `api-gateway` enrutando `/api/**` |
| 5 | Dockerfiles + `docker-compose.yml` + `database/init.sql` → todo con `docker compose up` |
| 6 | `frontend` Thymeleaf (menú, listados, formularios) |
| 7 | Documento PDF (7 secciones), diagrama, capturas, merge a `main` |

---

### Tarea 1: Verificar herramientas instaladas

- [ ] **Paso 1:** En PowerShell ejecutar:
```powershell
java -version
mvn -version
git --version
docker --version
docker compose version
```
Esperado: Java `21.x`; Git `2.4x+`; Docker `2x.x` y Compose `v2.x`. `mvn` puede faltar (cada servicio traerá `mvnw`).

- [ ] **Paso 2:** Instalar lo que falte:
  - JDK 21: `winget install EclipseAdoptium.Temurin.21.JDK`
  - Git: `winget install Git.Git`
  - Docker Desktop: `winget install Docker.DockerDesktop` (reiniciar; activar WSL 2 si lo pide)
- [ ] **Paso 3:** Con Docker Desktop abierto: `docker run --rm hello-world` → Esperado: "Hello from Docker!".

### Tarea 2: Identidad de Git

- [ ] **Paso 1:**
```powershell
git config --global user.name "<Nombre Apellido>"
git config --global user.email "<correo de la cuenta GitHub>"
git config --global init.defaultBranch main
git config --global core.autocrlf true
```
- [ ] **Paso 2:** `git config --global --list` → muestra los tres valores.

### Tarea 3: Repositorio local

**Archivos:** crear `.gitignore`, `README.md`; copiar `docs/superpowers/specs/…design.md` y este plan.

- [ ] **Paso 1:** `cd "$HOME\Desktop\Proyecto desarrollo 3\reservas-canchas"; git init`
- [ ] **Paso 2:** Agregar `.gitignore` (excluye `target/`, `.idea/`, `*.iml`, `.vscode/`, `.env`, `*.log`, `HELP.md`) y `README.md` (título, integrantes, stack, "cómo ejecutar: `docker compose up`").
- [ ] **Paso 3:** `git status` → no aparece ningún `target/` ni `.idea/`.
- [ ] **Paso 4:**
```powershell
git add .
git commit -m "chore: estructura inicial, diseño y plan de la fase 0"
git branch develop
```

### Tarea 4: Repositorio en GitHub

- [ ] **Paso 1:** En github.com → *New repository* → nombre `reservas-canchas`, **sin** README ni .gitignore (ya existen localmente). Visibilidad: pública (o privada + invitar al profe).
- [ ] **Paso 2:**
```powershell
git remote add origin https://github.com/<usuario>/reservas-canchas.git
git push -u origin main
git push -u origin develop
```
Esperado: login por navegador la primera vez; ambas ramas visibles en GitHub.
- [ ] **Paso 3:** *Settings → Collaborators* → invitar al compañero.
- [ ] **Paso 4:** *Settings → Branches* → rama por defecto: `develop` (los PR irán ahí).

**Criterio de terminado de la Fase 0:** el repo en GitHub muestra `main` y `develop`, README, `.gitignore` y la carpeta `docs/`.

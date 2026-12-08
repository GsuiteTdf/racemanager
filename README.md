# RaceManager

Plataforma web para campeonatos de simracing (Assetto Corsa): el **organizador** gestiona la
competencia y carga y publica los resultados; **pilotos, equipos y visitantes** consultan la
información pública (campeonato, calendario, posiciones, pilotos, resultados y servidores).

**Trabajo Final — Tecnicatura Universitaria en Programación (UTN)**
Integrantes: Diego Alejandro Velardes · Claudio Rodriguez · Gastón Cejas<br>
Tutor: Juan Ignacio Schiavonni

## Estado actual (MVP v2)

| Área | Estado |
|---|---|
| Seguridad: login BCrypt + JWT, roles, aislamiento por liga | ✅ Verificada en CI (32 pruebas, versión anterior) |
| Gestión: campeonatos, equipos, pilotos, circuitos, carreras y participantes (CA-03) | 🟦 Implementada; pruebas escritas, **pendientes de ejecutar en CI** |
| Importador JSON de Assetto Corsa: validación y vista previa | ✅ Verificado en CI (versión anterior) |
| Revisión: confirmación transaccional, rechazo y publicación | 🟦 Implementada; pruebas escritas, pendientes de CI |
| API pública: campeonatos, fechas, posiciones, pilotos, ficha, resultados, servidores | 🟦 Implementada; pruebas escritas, pendientes de CI |
| Estado de servidores | 🟨 Abstracción y degradación segura listas; **falta el adaptador al endpoint real** (sin datos inventados: muestra "Sin datos") |
| Frontend público y panel del organizador | ✅ 20 pruebas Vitest, build y `npm audit` OK |
| Esquema, migraciones 002-004 y datos DEMO | ✅ Verificados en MySQL 8.0 |
| OpenAPI / Swagger UI | 🟦 Configurada (`/swagger-ui.html`), pendiente de CI |
| Despliegue (Railway + MySQL + Vercel) | ⏳ Configuración lista; requiere autorizar las cuentas ([guía](docs/despliegue/despliegue.md)) |

Estados: ✅ verificado · 🟦 implementado, pendiente de pruebas en CI · 🟨 parcial · ⏳ pendiente.

> El entorno donde se desarrolló esta versión no tenía acceso a Maven Central: el backend se valida
> en GitHub Actions al abrir el Pull Request. Limitaciones conocidas al final de este documento.

## Flujo del MVP

```text
Organizador: login → campeonato → equipos y pilotos → carrera (circuito y fecha) → participantes
          → carga del JSON del servidor de Assetto Corsa → vista previa y validaciones
          → revisión: asociar cada CarId con un piloto, posición y puntos oficiales
          → confirmar (transaccional)  ─┐
          → o rechazar                  │ carrera CARGADA (no pública)
                                        ▼
          → publicar (registra quién y cuándo) → carrera PUBLICADA
Público:  inicio · campeonato (posiciones + calendario) · resultados · pilotos · servidores
```

- **Identidad de pilotos:** `CarId` solo vale dentro de cada archivo; la asociación con `piloto_id`
  es explícita. El frontend puede *sugerir* por coincidencia exacta de nombre, pero el organizador decide.
- **Puntos:** no hay un reglamento aprobado. El organizador asigna los **puntos oficiales** de cada
  resultado al confirmar (`resultado_sesion.puntos`); la tabla general los suma.
- **Lo público solo usa carreras `PUBLICADA`.** Las fechas `CARGADA` aparecen "En revisión" y sin resultados.

## Arquitectura

```text
React + Vite (Vercel) ──HTTPS/JSON──► Spring Boot 4 API (Railway) ──► MySQL 8 (Railway)
     /api/public/** (sin login)            │  JWT + @PreAuthorize + @ligaAccess
     /api/** (JWT)                         └─ EstadoServidorProvider → servidor AC (pendiente)
```

| Capa | Tecnologías |
|---|---|
| Backend | Java 21, Spring Boot 4.0, Spring Security, Spring Data JPA, jjwt, springdoc-openapi 3.0, Gradle |
| Frontend | React 19, TypeScript, Vite, React Router, Axios, Bootstrap 5 (tema propio) |
| Base de datos | MySQL 8.0.16+ (esquema en `database/schema.sql`) |
| CI | GitHub Actions: backend, esquema MySQL + migraciones + DEMO, frontend |

Módulos y responsabilidades: [`docs/arquitectura/modulos.md`](docs/arquitectura/modulos.md).

## Instalación local

### 1. Base de datos

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/demo/datos-demo.sql      # opcional: campeonato DEMO ficticio
mysql -u root -p < database/datos-desarrollo.sql     # opcional: usuarios de desarrollo
```

Bases creadas con versiones anteriores: aplicar en orden `database/migraciones/002…004`.

### 2. Backend

Variables de entorno (Spring Boot **no** lee archivos `.env`):

| Variable | Obligatoria | Descripción |
|---|---|---|
| `DB_URL` | no | JDBC de MySQL (por defecto `jdbc:mysql://localhost:3306/racemanager?serverTimezone=UTC`) |
| `DB_USER` / `DB_PASSWORD` | sí | Usuario de aplicación (no `root`) |
| `JWT_SECRET` | **sí** | ≥ 32 caracteres aleatorios; sin él la API no arranca |
| `JWT_EXPIRACION_MINUTOS` | no | Vigencia del token (60) |
| `CORS_ORIGENES` | no | Orígenes permitidos, separados por coma (`http://localhost:5173`) |
| `PORT` | no | Puerto HTTP (8080) |
| `ZONA_HORARIA` | no | Zona de la competencia (`America/Argentina/Buenos_Aires`). La base guarda UTC; fechas de carrera y auditoría se muestran en esta zona |
| `RACEMANAGER_ADMIN_EMAIL` / `RACEMANAGER_ADMIN_PASSWORD` | no | Crean el primer ADMIN si no existe (contraseña 12-72 caracteres) |
| `DB_INICIALIZAR` / `DB_CARGAR_DEMO` | no | `true`: crea el esquema en una base vacía / carga DEMO si falta (no destructivo) |
| `SERVIDORES_PROVEEDOR` + `RACEMANAGER_SERVIDORES_LISTA_0_ID`, `_NOMBRE`, `_URL_LIVE_TIMING` | no | Servidores a mostrar (ver [estado de servidores](docs/servidores/estado-servidores.md)) |

```powershell
$env:DB_USER="racemanager"; $env:DB_PASSWORD="<clave-local>"; $env:JWT_SECRET="<48+ caracteres aleatorios>"
$env:RACEMANAGER_ADMIN_EMAIL="admin@local.test"; $env:RACEMANAGER_ADMIN_PASSWORD="<clave-de-12+>"
cd backend; .\gradlew.bat bootRun
```

API: `http://localhost:8080` · Swagger UI: `http://localhost:8080/swagger-ui.html`

### 3. Frontend

```bash
cd frontend
npm ci
npm run dev        # http://localhost:5173 (proxy /api → :8080)
```

## Pruebas

```powershell
cd backend;  .\gradlew.bat test                 # H2 en memoria: seguridad, CA-03, importación, flujo integral
cd frontend; npm ci; npm test; npm run build
mysql -u root -p < database/pruebas/verificar-restricciones.sql   # solo en una base de prueba
```

La prueba integral `FlujoMvpIntegracionTest` recorre: login → campeonato → pilotos → carrera →
participantes → JSON → vista previa → confirmación → publicación → resultados públicos, posiciones y ficha.

## API

Documentación interactiva en `/swagger-ui.html` (JSON en `/v3/api-docs`). Resumen:

| Método | Ruta | Acceso |
|---|---|---|
| GET | `/api/health` | Público |
| POST | `/api/auth/login` · GET `/api/auth/me` | Público · autenticado |
| GET/POST | `/api/ligas` | ADMIN / MANAGER (cada Manager ve las suyas) |
| GET/POST | `/api/ligas/{ligaId}/equipos` · `/pilotos` | ADMIN o Manager de la liga |
| GET/POST | `/api/circuitos` | ADMIN / MANAGER |
| GET/POST | `/api/ligas/{ligaId}/carreras` · GET `/{carreraId}` | ADMIN o Manager de la liga |
| PUT | `/api/ligas/{ligaId}/carreras/{carreraId}/participantes` | ídem (solo PROGRAMADA) |
| POST | `…/carreras/{carreraId}/importaciones` (multipart `archivo`) · GET `…/{importacionId}` | ídem |
| POST | `…/importaciones/{importacionId}/confirmar` · `…/rechazar` | ídem |
| POST | `…/carreras/{carreraId}/publicar` | ídem (CARGADA + una CONFIRMADA) |
| GET | `/api/public/campeonatos` · `/{id}` · `/{id}/fechas` · `/{id}/posiciones` | Público |
| GET | `/api/public/pilotos?campeonatoId=` · `/api/public/pilotos/{id}` | Público |
| GET | `/api/public/carreras/{id}/resultados` · `/api/public/servidores` | Público |

Detalle del importador: [`docs/importacion/importador-ac-servidor.md`](docs/importacion/importador-ac-servidor.md).

## Despliegue

Frontend en **Vercel** (`frontend/`, `npm run build`, `dist`, `VITE_API_URL=https://<backend>/api`,
rewrites SPA en `frontend/vercel.json`); backend + MySQL en **Railway** (`railway.json` →
`backend/Dockerfile`, healthcheck `/api/health`). Paso a paso y verificación:
[`docs/despliegue/despliegue.md`](docs/despliegue/despliegue.md).

| Componente | URL |
|---|---|
| Frontend | _pendiente de despliegue_ |
| Backend | _pendiente de despliegue_ |

## Limitaciones conocidas

- **Estado de servidores:** el endpoint real del servidor de Assetto Corsa todavía no está
  documentado por el equipo; el sistema muestra "Sin datos" (nunca datos ficticios en producción).
- **Puntos:** se cargan a mano por resultado; no hay reglamento automático (decisión pendiente del equipo).
- Una importación confirmada no se puede revertir desde la interfaz (corrección = soporte manual).
- Una importación genera una única sesión por carrera (la que contiene el archivo).
- Sin límite de intentos de login ni revocación de tokens (vigencia corta: 60 min).
- Las fechas y horas se muestran tal como las carga el organizador (hora local de la liga).

## Documentación

| Documento | Ruta |
|---|---|
| Alcance y decisiones del MVP | [`docs/mvp/alcance-mvp.md`](docs/mvp/alcance-mvp.md) |
| Criterios de aceptación | [`docs/mvp/criterios-aceptacion.md`](docs/mvp/criterios-aceptacion.md) |
| Arquitectura y módulos | [`docs/arquitectura/modulos.md`](docs/arquitectura/modulos.md) |
| Modelo de datos | [`docs/db/modelo-datos.md`](docs/db/modelo-datos.md) |
| Importador de Assetto Corsa | [`docs/importacion/importador-ac-servidor.md`](docs/importacion/importador-ac-servidor.md) |
| Estado de servidores | [`docs/servidores/estado-servidores.md`](docs/servidores/estado-servidores.md) |
| Despliegue | [`docs/despliegue/despliegue.md`](docs/despliegue/despliegue.md) |
| Seguridad | [`docs/seguridad/seguridad.md`](docs/seguridad/seguridad.md) |
| Auditoría y trazabilidad | [`docs/auditoria/diagnostico-y-trazabilidad-2026-09-26.md`](docs/auditoria/diagnostico-y-trazabilidad-2026-09-26.md) |
| Propuesta original | [`docs/propuesta/propuesta-proyecto.md`](docs/propuesta/propuesta-proyecto.md) |
| Guía de integración y contribución | [`docs/integracion/guia-integracion.md`](docs/integracion/guia-integracion.md) · [`CONTRIBUTING.md`](CONTRIBUTING.md) |

## Repositorios

- Equipo: https://github.com/ClauRodriguez/racemanager
- Fork de Gastón: https://github.com/GsuiteTdf/racemanager

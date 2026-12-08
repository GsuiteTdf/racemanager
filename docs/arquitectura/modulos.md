# RaceManager — Arquitectura y Módulos

**Actualizado:** 2da entrega — se agrega el estado de cada módulo.
**Actualizado:** MVP v2.
Leyenda: ✅ implementado · 🟡 parcial · ⚪ pendiente · ➖ fuera del MVP

## Arquitectura general

```text
┌─────────────────────┐
│      FRONTEND       │  React + Vite
│  (módulos UI/rol)   │
└──────────┬──────────┘
           │ HTTP / REST (/api)
           ▼
┌─────────────────────┐
│       BACKEND       │  Spring Boot + Security + JPA
│   (módulos dominio) │
└──────────┬──────────┘
           ▼
┌─────────────────────┐
│      DATABASE       │  MySQL 8
│  database/schema.sql│
└─────────────────────┘

Assetto Corsa (archivos oficiales)
        │
        │ carga manual del Manager
        ▼
  Módulo Importación → API RaceManager

Seguridad: JWT en el encabezado Authorization; roles + pertenencia a la liga.
Ver docs/seguridad/seguridad.md
```

## Estructura del repositorio

```text
racemanager/
├── README.md
├── database/
│   ├── schema.sql              # Esquema MySQL canónico
│   ├── migraciones/            # Cambios para bases existentes
│   └── datos-desarrollo.sql    # Datos de prueba (solo desarrollo)
├── docs/
│   ├── propuesta/
│   ├── mvp/                    # Alcance y criterios de aceptación
│   ├── seguridad/
│   ├── importacion/
│   ├── db/
│   │   └── modelo-datos.md
│   └── arquitectura/
│       └── modulos.md          # Este documento
├── backend/                    # API Spring Boot
└── frontend/                   # App React + Vite
```

## Módulos Backend (`backend/`)

Paquete base: `com.racemanager.api`

| Módulo | Paquete | Responsabilidad | Estado |
|---|---|---|---|
| Auth | `auth` | Login, emisión y validación de JWT | ✅ login y `/me` · ADMIN inicial por variables de entorno |
| Usuario | `usuario` | Usuarios y roles | 🟡 entidades y repositorios |
| Liga | `liga` | Campeonatos, **aislamiento por liga** (`@ligaAccess`) | ✅ alta, consulta y control de pertenencia |
| Equipo | `equipo` | Equipos por liga | ✅ alta y listado mínimos |
| Piloto | `piloto` | Pilotos de la liga | ✅ alta y listado |
| Vehículo | `vehiculo` | Autos del simulador | ➖ |
| Circuito | `circuito` | Catálogo de circuitos | ✅ alta y listado |
| Carrera | `carrera` | Calendario, participantes y publicación | ✅ PROGRAMADA → CARGADA → PUBLICADA |
| Sesión | `sesion` | Sesiones, resultados (con puntos oficiales) y vueltas | ✅ creados al confirmar |
| Importación | `importacion` | JSON nativo de Assetto Corsa: vista previa, confirmación transaccional, rechazo | ✅ |
| Público | `publico` | API de solo lectura: campeonatos, fechas, posiciones, pilotos, resultados | ✅ |
| Servidores | `servidor` | Estado de servidores con proveedor intercambiable | 🟨 falta adaptador al endpoint real |
| Estadística | `estadistica` | Rendimiento y comparaciones | ➖ salvo historial básico |
| Common / Config | `common`, `config` | Healthcheck, errores, seguridad, OpenAPI, inicialización de base y ADMIN inicial | ✅ |

## Módulos Frontend (`frontend/`)

| Módulo | Carpeta | Responsabilidad | Estado |
|---|---|---|---|
| Layout y componentes | `src/componentes` | Navegación responsive, tablas, calendario, tarjetas de servidor, guardia de sesión | ✅ |
| Público | `src/paginas/publico` | Inicio, campeonatos, posiciones, calendario, resultados, pilotos, ficha, servidores (30 s) | ✅ |
| Administración | `src/paginas/admin` | Campeonatos, equipos, pilotos, circuitos, carreras, participantes, importación, revisión y publicación | ✅ |
| Auth | `src/modules/auth` | Login | ✅ |
| Services / tipos / utils | `src/services`, `src/tipos`, `src/utils` | Cliente Axios con JWT, contratos de la API, formato y validación de la revisión | ✅ (pruebas Vitest) |
| Landing (anterior) | `src/modules/landing` | Placeholder original, reemplazado por `paginas/publico/InicioPage` | ➖ sin uso |

## Base de datos

- Script: [`database/schema.sql`](../../database/schema.sql)
- Documentación: [`docs/db/modelo-datos.md`](../db/modelo-datos.md)

# Despliegue — Railway (backend + MySQL) y Vercel (frontend)

> Requisito: CI en verde. No desplegar si el job *Backend* del Pull Request falla.
> Ningún secreto va al repositorio: todo se configura como variable en cada plataforma.

## 1. Railway: MySQL

1. Crear un proyecto en Railway → **New** → **Database** → **MySQL**.
2. En el servicio MySQL, pestaña **Variables**, quedan disponibles `MYSQLHOST`, `MYSQLPORT`,
   `MYSQLDATABASE`, `MYSQLUSER` y `MYSQLPASSWORD` (Railway las genera).

## 2. Railway: backend

1. **New** → **GitHub Repo** → seleccionar el repositorio y la branch a desplegar.
2. Settings del servicio:
   - **Root Directory:** vacío (raíz del repositorio). `railway.json` indica construir con
     `backend/Dockerfile` (necesita `database/` para el esquema y los datos DEMO).
   - **Healthcheck:** `/api/health` (ya definido en `railway.json`).
   - **Networking → Generate Domain** para obtener `https://<backend>.up.railway.app`.
3. Variables del servicio backend (usar referencias de Railway para la base):

| Variable | Valor |
|---|---|
| `DB_URL` | `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?serverTimezone=UTC` |
| `DB_USER` | `${{MySQL.MYSQLUSER}}` |
| `DB_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}` |
| `JWT_SECRET` | 48+ caracteres aleatorios (`openssl rand -base64 48`) |
| `JWT_EXPIRACION_MINUTOS` | `60` |
| `ZONA_HORARIA` | opcional; por defecto `America/Argentina/Buenos_Aires` (la JVM de Railway corre en UTC: sin esta fijación las fechas se verían 3 h corridas) |
| `CORS_ORIGENES` | `https://<frontend>.vercel.app` (sin barra final; varios separados por coma) |
| `DB_INICIALIZAR` | `true` (crea el esquema solo si la base está vacía; nunca borra) |
| `DB_CARGAR_DEMO` | `true` para la demo (carga el campeonato DEMO solo si no existe) |
| `RACEMANAGER_ADMIN_EMAIL` | email del organizador |
| `RACEMANAGER_ADMIN_PASSWORD` | contraseña de 12 a 72 caracteres (crea el ADMIN solo si no existe) |

`PORT` lo define Railway; el backend lo usa (`server.port=${PORT:8080}`).

4. Verificar: `https://<backend>/api/health` → `{"status":"UP",…}` y
   `https://<backend>/api/public/campeonatos` → lista con el campeonato DEMO.

## 3. Vercel: frontend

1. **Add New → Project** → importar el repositorio.
2. **Root Directory:** `frontend` · Framework: **Vite** · Build: `npm run build` · Output: `dist`.
   **Node.js Version:** 22.x o superior (Vitest 5 y Vite 7 lo requieren; es la misma versión del CI).
3. Variable de entorno: `VITE_API_URL=https://<backend>.up.railway.app/api`.
4. `frontend/vercel.json` reescribe todas las rutas a `index.html`: `/pilotos/5` o
   `/campeonatos/1` cargan directamente sin 404.
5. Volver a Railway y poner el dominio de Vercel en `CORS_ORIGENES`.

## 4. Verificación (no basta con "deploy exitoso")

Automática: GitHub → **Actions → Smoke test de producción → Run workflow** con las dos URLs.
Comprueba health, API pública, 401 en administración y rutas directas de la SPA.

Manual, desde el frontend desplegado:

- [ ] Inicio carga campeonato, líderes, próxima fecha y servidores (o "Sin datos").
- [ ] `/campeonatos/<id>` muestra posiciones y calendario; `/pilotos/<id>` la ficha.
- [ ] Recargar el navegador en `/pilotos/<id>` no da 404.
- [ ] Login con el ADMIN inicial → `/admin`.
- [ ] Crear carrera, participantes, cargar `backend/src/test/resources/ejemplos/ac-servidor-carrera.json`
      (o un JSON real), revisar, confirmar y publicar.
- [ ] La carrera aparece en la web pública y la tabla de posiciones suma los puntos.

## 5. Limitaciones conocidas

- `/api/health` responde `UP` apenas arranca Tomcat; en el primer arranque con `DB_CARGAR_DEMO=true`
  el campeonato DEMO aparece uno o dos segundos después.
- Un archivo rechazado no puede volver a cargarse en la misma carrera (la huella SHA-256 es única por
  carrera, para evitar duplicados). En esta versión no hay forma de reactivar un rechazo desde la
  interfaz: revisar bien antes de rechazar.
- Los roles viajan en el JWT: desactivar un usuario corta su acceso cuando vence el token
  (`JWT_EXPIRACION_MINUTOS`).
- El estado de servidores usa el proveedor `no-disponible` hasta contar con el endpoint real
  (ver `docs/servidores/estado-servidores.md`).

## 6. Base de datos existente

`DB_INICIALIZAR` no modifica una base que ya tiene tablas. Para actualizar una base de una versión
anterior aplicar manualmente, con respaldo previo, las migraciones de `database/migraciones/` que
falten (ver `database/README.md`). No ejecutar `schema.sql` sobre una base con datos.

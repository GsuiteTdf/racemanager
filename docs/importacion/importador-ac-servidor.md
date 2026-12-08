# Importador V1 — JSON nativo del servidor dedicado de Assetto Corsa

**Estado (MVP v2):** carga y vista previa, **revisión con asociación de pilotos, confirmación
transaccional, rechazo y publicación** implementados en backend y frontend (`/admin`).

```text
PROCESADA (vista previa) ──confirmar──► CONFIRMADA  ──► carrera CARGADA ──publicar──► PUBLICADA
          └────────────rechazar──────► RECHAZADA
```

## Formato elegido y referencia verificable

El lector acepta **JSON del servidor dedicado de Assetto Corsa original**, no Assetto Corsa
Competizione. Se estudiaron las muestras históricas utilizadas en Simresults:

- [Carrera de Monza: 2015_10_17_9_49_RACE.json](https://github.com/mauserrifle/simresults/blob/develop/tests/logs/assettocorsa-server-json/2015_10_17_9_49_RACE.json)
- [Clasificación: 2015_10_17_9_30_QUALIFY.json](https://github.com/mauserrifle/simresults/blob/develop/tests/logs/assettocorsa-server-json/2015_10_17_9_30_QUALIFY.json)
- [Caso especial: Events = null](https://github.com/mauserrifle/simresults/blob/develop/tests/logs/assettocorsa-server-json/race.changed.with.null.events.json)

El repositorio incorpora además `ac-servidor-monza-historico-anonimizado.json`: versión\nreducida y anonimizada del archivo público de Monza 2015, con los 17 coches, 82 vueltas y\n129 tipos de evento, pero sin nombres ni identificadores reales. Se conserva la licencia ISC\ndel proyecto de origen en `backend/src/test/resources/ejemplos/LICENCIA_SIMRESULTS.txt`.\n\nEl archivo sintético **`backend/src/test/resources/ejemplos/ac-servidor-carrera.json`** respeta los
campos observados, pero contiene nombres e identificadores ficticios. No se incorporaron al
repositorio datos personales ni Steam IDs de los archivos públicos.

| JSON original | Uso en RaceManager |
|---|---|
| `TrackName`, `TrackConfig`, `Type`, `RaceLaps` | Metadatos de la sesión |
| `Cars[*].CarId`, `Driver.Name`, `Driver.Team`, `Model` | Referencias locales de pilotos y vehículos |
| `Result[*].DriverName`, `CarId`, `BestLap`, `TotalTime` | Vista previa ordenada tal como llegó |
| `Laps[*].CarId`, `LapTime`, `Sectors`, `Cuts` | Vueltas, tiempos en **milisegundos**, sectores y cortes |
| `Events` | Cantidad de eventos; no se almacenan detalles de incidentes en V1 |

Los datos externos `Driver.Guid` y `DriverGuid` se **descartan** en V1. `CarId` identifica un
vehículo **dentro de ese archivo**, no a un usuario estable entre carreras.

**Importante:** `ordenEnArchivo` es un orden provisional. Sin verificar en una liga real la regla de
ordenamiento de `Result` para cada tipo de sesión, no corresponde presentarlo como posición
oficial, ni usarlo para adjudicar puntos.

## API protegida

Se requiere un JWT válido de un `MANAGER` de la liga o un `ADMIN`. Además del control de liga,
el servicio verifica que la carrera indicada pertenece a esa liga. Antes de probar la API hay
que disponer de una carrera registrada (`POST /api/ligas/{ligaId}/carreras`) con participantes.

### Subir un archivo JSON (multipart)

```
POST /api/ligas/{ligaId}/carreras/{carreraId}/importaciones
Authorization: Bearer <token>
Content-Type: multipart/form-data
Campo: archivo (archivo.json)
```

Desde PowerShell con `curl.exe` (reemplazar todos los valores de ejemplo):

```powershell
curl.exe -X POST `
  -H "Authorization: Bearer $env:RACEMANAGER_TOKEN" `
  -F "archivo=@C:\ruta\resultado.json;type=application/json" `
  http://localhost:8080/api/ligas/1/carreras/1/importaciones
```

Respuesta: `201 Created` con `id`, `sha256`, `estado: PROCESADA` y un objeto `resultado` que
contiene circuito, sesión, participantes, vueltas y advertencias.

### Recuperar la previsualización almacenada

```
GET /api/ligas/{ligaId}/carreras/{carreraId}/importaciones/{importacionId}
Authorization: Bearer <token>
```

El resumen normalizado se guarda en `importacion_carrera.detalle_json` (agregado por la migración
003). No se guarda el archivo original ni sus GUID. La vista previa sigue disponible tras
reiniciar el backend.

### Validaciones implementadas

- Solo `.json`, contenido no vacío y límite de **2 MiB** (también impuesto a nivel HTTP).
- JSON bien formado, tipo `RACE`, `QUALIFY` o `PRACTICE`; `Cars`/`Result` no vacíos.
- Identificadores `CarId` únicos, correspondencia de resultados con vehículos y tiempos en rango.
- Las vueltas se asocian por `CarId`. Los eventos nulos se admiten con advertencia.
- SHA-256 para impedir el mismo archivo dos veces en **la misma carrera** (`409`).
- El Manager no puede cargar o leer importaciones de otra liga (`403`).
- No se importan nuevas muestras en carreras publicadas o canceladas (`409`).
- Solo se cargan archivos mientras la carrera está `PROGRAMADA` (`409` en otro caso).
- La carga **no cambia** el estado de la carrera ni publica: eso ocurre al confirmar y publicar.

### Confirmar (revisión del organizador)

```
POST /api/ligas/{ligaId}/carreras/{carreraId}/importaciones/{importacionId}/confirmar
{ "asignaciones": [
    { "carId": 9, "pilotoId": 12, "posicion": 1, "puntos": 25 },
    { "carId": 4, "pilotoId": 15, "posicion": 2, "puntos": 18 } ] }
```

Reglas (cualquier incumplimiento → `400`/`409` y **no se escribe nada**):

- La carrera debe estar `PROGRAMADA`, la importación `PROCESADA` y no puede existir otra `CONFIRMADA`.
- Cada `CarId` del archivo se asocia con exactamente un piloto **inscripto** en la carrera; sin
  repetir pilotos ni posiciones. No se asocian identidades por nombre en el backend (el frontend
  solo sugiere coincidencias exactas para que el organizador las verifique).
- `posicion` es la oficial (si se omite, el orden del archivo); `puntos` son los oficiales
  (0 a 9999,99; no hay reglamento fijo en el código).
- En una transacción: crea la `sesion` (RACE→CARRERA, QUALIFY→CLASIFICACION, PRACTICE→PRACTICA),
  los `resultado_sesion` y las `vuelta` (sectores ausentes como NULL; vuelta válida si no tuvo
  cortes), marca la importación `CONFIRMADA` (revisor y fecha) y la carrera `CARGADA`.

### Rechazar

`POST …/importaciones/{importacionId}/rechazar` → `RECHAZADA` (revisor y fecha). No genera resultados.

### Publicar

`POST /api/ligas/{ligaId}/carreras/{carreraId}/publicar` → exige carrera `CARGADA` y exactamente una
importación `CONFIRMADA`; registra `publicada_en` y `publicada_por`. Desde ese momento los resultados
aparecen en `/api/public/**`.

## Migración de bases ya existentes

Aplicar **una vez**, después de la 002 si fuera necesaria:

```bash
mysql -u root -p < database/migraciones/003_detalle_importacion.sql
```

Una base nueva creada con `database/schema.sql` ya incluye la columna. El CI prueba tanto una
base nueva como una base v1 con migraciones 002 + 003. No aplicar manualmente las migraciones
sobre la base de un compañero sin respaldo.

## Segunda modalidad: Race Explorer (futuro)

El proyecto de Diego, [Assetto Corsa Race Explorer](https://github.com/pecamardelli/Assetto-Corsa-Race-Explorer),
usa un módulo propio `scripts/racestats.py` que captura datos **durante la partida** y escribe
archivos `stats_*.json`, con una estructura **diferente**. Su archivo de ejemplo ofrece
`session_info` (`track`, `race_laps`, `session_type`, `finished`) y `driver_statistics` con
posiciones, vueltas, accidentes y puntuaciones calculadas por la aplicación. No es el JSON
nativo del servidor dedicado.

El punto de extensión `AdaptadorResultados` devuelve un `ResultadoParseado` neutral.
Para la segunda modalidad habrá que implementar `RaceExplorerJsonParser` independiente, mapear
sus campos y decidir expresamente qué puntuaciones calculadas y estados de carrera son
pertinentes al reglamento de RaceManager. El formato `session_info.finished` puede faltar
en archivos antiguos; no se debe inferir que una sesión fue finalizada si no hay evidencia.

El repositorio Race Explorer no muestra una licencia en su raíz: se lo utilizó como **referencia
de arquitectura y formato**, no se copió su código fuente. Corresponde definir condiciones de
uso antes de incorporar componentes de terceros.

## Pendientes

1. Confirmar los campos contra dos archivos **actuales** de una liga real, anonimizados.
2. Revertir una importación confirmada antes de publicar (hoy requiere intervención manual).
3. Varias sesiones por carrera (clasificación + carrera): la base admite una sola importación
   confirmada por carrera; definir con el equipo si se amplía.
4. Adaptador para el formato de Race Explorer (segunda modalidad).

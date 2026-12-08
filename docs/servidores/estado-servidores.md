# Estado de servidores de Assetto Corsa

## Diseño

```text
GET /api/public/servidores ──► ServidorService (caché 15 s, degradación) ──► EstadoServidorProvider
                                       ▲                                        ├─ no-disponible (producción por defecto)
             configuración confiable (racemanager.servidores.lista)              ├─ fixture (solo perfiles dev/test)
                                                                                 └─ http (pendiente: endpoint real)
```

- **DTO neutral** `EstadoServidor`: id, nombre, disponibilidad (`ONLINE` / `OFFLINE` /
  `NO_DISPONIBLE`), circuito, sesión actual, pilotos conectados, evento en curso, tipo de evento,
  enlace de live timing, momento de actualización y **fuente** del dato.
- **Sin SSRF:** los servidores se declaran en la configuración del backend; el público nunca envía
  URLs. El enlace de live timing solo se entrega si es `http`/`https`.
- **Sin datos inventados:** mientras no exista el adaptador real, la fuente es `NO_CONFIGURADA` y
  el frontend muestra "Sin datos". El proveedor `fixture` (datos de prueba identificados como
  `FIXTURE_DESARROLLO`) no se registra en producción aunque se configure.
- **Frontend:** `/servidores` y el inicio consultan cada 30 s.

## Configuración

```properties
racemanager.servidores.proveedor=no-disponible
racemanager.servidores.lista[0].id=principal
racemanager.servidores.lista[0].nombre=Servidor principal
racemanager.servidores.lista[0].url-live-timing=https://ejemplo.org/live
# url-estado: endpoint que usará el adaptador HTTP cuando esté definido
```

Como variables de entorno (Railway): `RACEMANAGER_SERVIDORES_LISTA_0_ID`,
`RACEMANAGER_SERVIDORES_LISTA_0_NOMBRE`, `RACEMANAGER_SERVIDORES_LISTA_0_URL_LIVE_TIMING`.

## Pendiente: adaptador HTTP real

No se encontró en el repositorio ni en las branches del equipo la documentación del endpoint que
investiga Claudio, por lo que **no se implementó** un adaptador con un payload supuesto. Cuando esté
disponible:

1. Agregar un ejemplo real anonimizado de la respuesta en `backend/src/test/resources/servidores/`.
2. Implementar `HttpEstadoServidorProvider` (`@Component("http")`) que consulte solo
   `ServidorConfigurado.urlEstado()`, con timeout corto (≤ 3 s), sin seguir redirecciones a otros
   hosts, y que traduzca la respuesta al DTO neutral; ante error devolver `OFFLINE`/`NO_DISPONIBLE`.
3. Probarlo con el ejemplo y activar `SERVIDORES_PROVEEDOR=http`.

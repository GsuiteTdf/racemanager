package com.racemanager.api.servidor;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Estado de los servidores configurados, con caché breve para no consultar la fuente en cada
 * solicitud (el frontend actualiza aproximadamente cada 30 s). Si el proveedor falla, se
 * degrada a NO_DISPONIBLE en lugar de devolver un error.
 */
@Service
public class ServidorService {

    private static final Logger LOG = LoggerFactory.getLogger(ServidorService.class);

    private final ServidoresProperties propiedades;
    private final EstadoServidorProvider proveedor;
    private final String nombreProveedor;
    private final Map<String, EstadoServidor> cache = new ConcurrentHashMap<>();
    private final Clock reloj = Clock.systemUTC();

    public ServidorService(ServidoresProperties propiedades, Map<String, EstadoServidorProvider> proveedores) {
        this.propiedades = propiedades;
        EstadoServidorProvider elegido = proveedores.get(propiedades.proveedor());
        if (elegido == null) {
            LOG.warn("Proveedor de estado de servidores '{}' no disponible en este entorno; se usa '{}'",
                propiedades.proveedor(), NoDisponibleEstadoServidorProvider.NOMBRE);
            elegido = proveedores.get(NoDisponibleEstadoServidorProvider.NOMBRE);
        }
        this.proveedor = elegido;
        this.nombreProveedor = proveedores.entrySet().stream()
            .filter(e -> e.getValue() == this.proveedor).map(Map.Entry::getKey).findFirst().orElse("desconocido");
    }

    public List<EstadoServidor> estados() {
        return propiedades.listaSegura().stream().map(this::estado).toList();
    }

    public String proveedorActivo() {
        return nombreProveedor;
    }

    private EstadoServidor estado(ServidorConfigurado servidor) {
        Instant ahora = Instant.now(reloj);
        EstadoServidor previo = cache.get(servidor.id());
        if (previo != null && previo.actualizadoEn() != null
                && previo.actualizadoEn().plus(propiedades.cache()).isAfter(ahora)) {
            return previo;
        }
        EstadoServidor nuevo;
        try {
            nuevo = proveedor.obtenerEstado(servidor);
        } catch (RuntimeException ex) {
            LOG.warn("No se pudo obtener el estado del servidor {}: {}", servidor.id(), ex.getMessage());
            nuevo = EstadoServidor.noDisponible(servidor, "ERROR_FUENTE", ahora);
        }
        if (nuevo == null) {
            nuevo = EstadoServidor.noDisponible(servidor, "SIN_RESPUESTA", ahora);
        }
        cache.put(servidor.id(), nuevo);
        return nuevo;
    }
}

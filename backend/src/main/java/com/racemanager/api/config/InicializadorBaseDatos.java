package com.racemanager.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.regex.Pattern;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

/**
 * Inicialización opcional y NO destructiva de una base nueva (pensada para el despliegue).
 *
 * <ul>
 *   <li>{@code racemanager.db.inicializar=true}: si la base está vacía (no existe la tabla
 *       {@code rol}) ejecuta {@code database/schema.sql}. Si ya existe, no toca nada.</li>
 *   <li>{@code racemanager.db.cargar-demo=true}: carga {@code database/demo/datos-demo.sql}
 *       solo si el campeonato DEMO no existe.</li>
 * </ul>
 * Las sentencias {@code CREATE DATABASE} y {@code USE} se omiten: se usa la base indicada en
 * {@code DB_URL}. Nunca borra tablas ni datos. Desactivado por defecto (y en las pruebas).
 */
@Component
@Order(1)
public class InicializadorBaseDatos implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(InicializadorBaseDatos.class);
    static final String NOMBRE_CAMPEONATO_DEMO = "Campeonato DEMO RaceManager";
    private static final Pattern CREATE_DATABASE = Pattern.compile("(?is)CREATE\\s+DATABASE\\b[^;]*;");
    private static final Pattern USE = Pattern.compile("(?im)^\\s*USE\\s+[`\\w]+\\s*;");
    /** Comentarios de línea: se quitan antes de ejecutar (los scripts no usan "--" en textos). */
    private static final Pattern COMENTARIO = Pattern.compile("(?m)--[^\\n]*$");

    private final DataSource dataSource;
    private final JdbcTemplate jdbc;
    private final boolean inicializar;
    private final boolean cargarDemo;

    public InicializadorBaseDatos(DataSource dataSource,
            @Value("${racemanager.db.inicializar:false}") boolean inicializar,
            @Value("${racemanager.db.cargar-demo:false}") boolean cargarDemo) {
        this.dataSource = dataSource;
        this.jdbc = new JdbcTemplate(dataSource);
        this.inicializar = inicializar;
        this.cargarDemo = cargarDemo;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (inicializar && !existeTabla("rol")) {
            LOG.info("Base vacía: se crea el esquema de RaceManager");
            ejecutar("db/schema.sql");
        }
        if (cargarDemo && existeTabla("liga")) {
            Integer existentes = jdbc.queryForObject("SELECT COUNT(*) FROM liga WHERE nombre = ?",
                Integer.class, NOMBRE_CAMPEONATO_DEMO);
            if (existentes != null && existentes == 0) {
                LOG.info("Se cargan los datos DEMO (ficticios)");
                ejecutar("db/datos-demo.sql");
            }
        }
    }

    private boolean existeTabla(String tabla) {
        Integer cantidad = jdbc.queryForObject(
            "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = ?",
            Integer.class, tabla);
        return cantidad != null && cantidad > 0;
    }

    private void ejecutar(String recurso) throws IOException, SQLException {
        ClassPathResource script = new ClassPathResource(recurso);
        if (!script.exists()) {
            throw new IllegalStateException("No se encontró " + recurso + " en el empaquetado del backend");
        }
        String sql;
        try (InputStream in = script.getInputStream()) {
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        sql = COMENTARIO.matcher(sql).replaceAll("");
        sql = USE.matcher(CREATE_DATABASE.matcher(sql).replaceAll("")).replaceAll("");
        try (Connection conexion = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(conexion,
                new EncodedResource(new ByteArrayResource(sql.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8));
        }
    }
}

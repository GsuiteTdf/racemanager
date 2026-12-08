package com.racemanager.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.jayway.jsonpath.JsonPath;
import com.racemanager.api.carrera.Carrera;
import com.racemanager.api.carrera.CarreraPilotoRepository;
import com.racemanager.api.carrera.CarreraRepository;
import com.racemanager.api.circuito.CircuitoRepository;
import com.racemanager.api.equipo.EquipoRepository;
import com.racemanager.api.importacion.ImportacionCarrera;
import com.racemanager.api.importacion.ImportacionCarreraRepository;
import com.racemanager.api.liga.LigaRepository;
import com.racemanager.api.piloto.PilotoRepository;
import com.racemanager.api.sesion.ResultadoSesionRepository;
import com.racemanager.api.sesion.SesionRepository;
import com.racemanager.api.sesion.VueltaRepository;
import com.racemanager.api.usuario.Rol;
import com.racemanager.api.usuario.RolRepository;
import com.racemanager.api.usuario.Usuario;
import com.racemanager.api.usuario.UsuarioRepository;

/**
 * Prueba integral del flujo del MVP (H2, perfil test):
 * login → campeonato → equipo y pilotos → carrera → participantes → carga JSON → vista previa →
 * confirmación transaccional → publicación → API pública (resultados, posiciones, ficha de piloto).
 * Incluye los casos negativos de seguridad (anónimo, rol incorrecto, manager de otra liga,
 * recurso inexistente) y de reglas del flujo.
 */
@SpringBootTest
@ActiveProfiles("test")
class FlujoMvpIntegracionTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @Autowired private WebApplicationContext contexto;
    @Autowired private PasswordEncoder encoder;
    @Autowired private RolRepository roles;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private LigaRepository ligas;
    @Autowired private EquipoRepository equipos;
    @Autowired private PilotoRepository pilotos;
    @Autowired private CircuitoRepository circuitos;
    @Autowired private CarreraRepository carreras;
    @Autowired private CarreraPilotoRepository participantes;
    @Autowired private ImportacionCarreraRepository importaciones;
    @Autowired private SesionRepository sesiones;
    @Autowired private ResultadoSesionRepository resultados;
    @Autowired private VueltaRepository vueltas;

    private MockMvc mvc;
    private String managerA;
    private String managerB;
    private String piloto;

    @BeforeEach
    void preparar() throws Exception {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        vueltas.deleteAll();
        resultados.deleteAll();
        sesiones.deleteAll();
        importaciones.deleteAll();
        participantes.deleteAll();
        carreras.deleteAll();
        pilotos.deleteAll();
        equipos.deleteAll();
        circuitos.deleteAll();
        ligas.deleteAll();
        usuarios.deleteAll();
        roles.deleteAll();

        Rol manager = roles.save(new Rol(Rol.MANAGER, "Manager"));
        Rol rolPiloto = roles.save(new Rol(Rol.PILOTO, "Piloto"));
        crearUsuario("manager.a@test.local", manager);
        crearUsuario("manager.b@test.local", manager);
        crearUsuario("piloto@test.local", rolPiloto);
        managerA = login("manager.a@test.local");
        managerB = login("manager.b@test.local");
        piloto = login("piloto@test.local");
    }

    // ------------------------------------------------------------------ flujo completo

    @Test
    void flujoCompletoDeCargaRevisionPublicacionYConsultaPublica() throws Exception {
        Escenario e = escenario();

        // Carga del JSON (vista previa, PROCESADA) y lectura de la vista previa
        Long importacion = cargarMuestra(e.liga, e.carrera, managerA);
        enviar(get(urlImportaciones(e.liga, e.carrera) + "/" + importacion), managerA)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estado").value("PROCESADA"))
            .andExpect(jsonPath("$.resultado.participantes.length()").value(2));

        // Antes de confirmar: no se publica ni hay resultados públicos
        enviar(post(urlCarrera(e.liga, e.carrera) + "/publicar"), managerA).andExpect(status().isConflict());
        mvc.perform(get("/api/public/carreras/" + e.carrera + "/resultados")).andExpect(status().isNotFound());

        // Confirmación transaccional con asociación explícita CarId → piloto y puntos oficiales
        enviarJson(post(urlImportaciones(e.liga, e.carrera) + "/" + importacion + "/confirmar"), managerA,
            confirmacion(e.pilotoA, e.pilotoB, "25", "18"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estado").value("CONFIRMADA"));
        assertThat(carreras.findById(e.carrera).orElseThrow().getEstado()).isEqualTo(Carrera.Estado.CARGADA);
        assertThat(sesiones.count()).isEqualTo(1);
        assertThat(resultados.count()).isEqualTo(2);
        assertThat(vueltas.count()).isEqualTo(3);

        // CARGADA todavía no es pública: el calendario la muestra EN_REVISION y sin puntos
        mvc.perform(get("/api/public/carreras/" + e.carrera + "/resultados")).andExpect(status().isNotFound());
        mvc.perform(get("/api/public/campeonatos/" + e.liga + "/fechas"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].estado").value("EN_REVISION"));
        mvc.perform(get("/api/public/campeonatos/" + e.liga + "/posiciones"))
            .andExpect(jsonPath("$[0].puntos").value(0.0));

        // Publicación
        enviar(post(urlCarrera(e.liga, e.carrera) + "/publicar"), managerA)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estado").value("PUBLICADA"));
        Carrera publicada = carreras.findById(e.carrera).orElseThrow();
        assertThat(publicada.getPublicadaEn()).isNotNull();
        assertThat(publicada.getPublicadaPor()).isNotNull();

        // API pública
        String resultadosPublicos = mvc.perform(get("/api/public/carreras/" + e.carrera + "/resultados"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sesiones[0].tipo").value("CARRERA"))
            .andExpect(jsonPath("$.sesiones[0].resultados.length()").value(2))
            .andExpect(jsonPath("$.sesiones[0].resultados[0].piloto").value("Rapido"))
            .andReturn().getResponse().getContentAsString();
        assertThat(resultadosPublicos).doesNotContain("ID_SIMULADO").doesNotContain("@test.local");

        mvc.perform(get("/api/public/campeonatos/" + e.liga + "/posiciones"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].piloto").value("Rapido"))
            .andExpect(jsonPath("$[0].puntos").value(25.0))
            .andExpect(jsonPath("$[0].diferencia").value(0.0))
            .andExpect(jsonPath("$[1].piloto").value("Constante"))
            .andExpect(jsonPath("$[1].diferencia").value(7.0));

        mvc.perform(get("/api/public/pilotos/" + e.pilotoA))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.posicion").value(1))
            .andExpect(jsonPath("$.victorias").value(1))
            .andExpect(jsonPath("$.podios").value(1))
            .andExpect(jsonPath("$.carrerasDisputadas").value(1))
            .andExpect(jsonPath("$.mejorVueltaMs").value(98907))
            .andExpect(jsonPath("$.resultadosRecientes.length()").value(1));

        mvc.perform(get("/api/public/pilotos").param("campeonatoId", e.liga.toString()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/public/campeonatos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].fechasPublicadas").value(1));

        // Una carrera publicada ya no admite nuevas importaciones
        mvc.perform(multipart(urlImportaciones(e.liga, e.carrera)).file(muestra("otra.json", "{}"))
                .header(HttpHeaders.AUTHORIZATION, bearer(managerA)))
            .andExpect(status().isConflict());
    }

    // ------------------------------------------------------------------ CA-03: seguridad y validación

    @Test
    void altaDeCampeonatoRequiereRolDeGestion() throws Exception {
        mvc.perform(post("/api/ligas").contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"X\"}"))
            .andExpect(status().isUnauthorized());
        enviarJson(post("/api/ligas"), piloto, "{\"nombre\":\"X\"}").andExpect(status().isForbidden());
        enviarJson(post("/api/ligas"), managerA, "{\"nombre\":\"\"}").andExpect(status().isBadRequest());
        enviarJson(post("/api/circuitos"), piloto, "{\"nombre\":\"Monza\"}").andExpect(status().isForbidden());
    }

    @Test
    void managerDeOtraLigaNoGestionaRecursosAjenos() throws Exception {
        Escenario e = escenario();
        enviar(get(urlCarrera(e.liga, e.carrera)), managerB).andExpect(status().isForbidden());
        enviar(get("/api/ligas/" + e.liga + "/pilotos"), managerB).andExpect(status().isForbidden());
        enviarJson(post("/api/ligas/" + e.liga + "/carreras"), managerB,
            "{\"nombre\":\"Intrusa\",\"circuitoId\":" + e.circuito + ",\"fechaHora\":\"2027-01-01T20:00:00\"}")
            .andExpect(status().isForbidden());
        enviarJson(put(urlCarrera(e.liga, e.carrera) + "/participantes"), managerB, "{\"pilotoIds\":[]}")
            .andExpect(status().isForbidden());
        enviar(post(urlCarrera(e.liga, e.carrera) + "/publicar"), managerB).andExpect(status().isForbidden());
        enviar(get(urlCarrera(e.liga, e.carrera)), piloto).andExpect(status().isForbidden());
    }

    @Test
    void recursosInexistentesYDeOtraLigaSeRechazan() throws Exception {
        Escenario a = escenario();
        Long ligaB = crearLiga(managerB, "Liga B");
        Long equipoB = crearEquipo(managerB, ligaB, "Equipo B");
        Long pilotoB = crearPiloto(managerB, ligaB, equipoB, "Ajeno");

        enviar(get(urlCarrera(a.liga, 999_999L)), managerA).andExpect(status().isNotFound());
        // Equipo de otra liga para un piloto propio
        enviarJson(post("/api/ligas/" + a.liga + "/pilotos"), managerA,
            "{\"nombre\":\"N\",\"nickname\":\"N\",\"equipoId\":" + equipoB + "}")
            .andExpect(status().isBadRequest());
        // Piloto de otra liga como participante
        enviarJson(put(urlCarrera(a.liga, a.carrera) + "/participantes"), managerA,
            "{\"pilotoIds\":[" + a.pilotoA + "," + pilotoB + "]}")
            .andExpect(status().isBadRequest());
        // Circuito inexistente
        enviarJson(post("/api/ligas/" + a.liga + "/carreras"), managerA,
            "{\"nombre\":\"F2\",\"circuitoId\":999999,\"fechaHora\":\"2027-01-01T20:00:00\"}")
            .andExpect(status().isBadRequest());
        // Campeonato público inexistente
        mvc.perform(get("/api/public/campeonatos/999999")).andExpect(status().isNotFound());
    }

    // ------------------------------------------------------------------ importación: reglas

    @Test
    void confirmacionInvalidaNoEscribeNadaYRechazoImpideConfirmar() throws Exception {
        Escenario e = escenario();
        Long importacion = cargarMuestra(e.liga, e.carrera, managerA);
        String url = urlImportaciones(e.liga, e.carrera) + "/" + importacion;

        // Falta asignar un CarId
        enviarJson(post(url + "/confirmar"), managerA,
            "{\"asignaciones\":[{\"carId\":9,\"pilotoId\":" + e.pilotoA + ",\"puntos\":25}]}")
            .andExpect(status().isBadRequest());
        // Mismo piloto para dos CarId
        enviarJson(post(url + "/confirmar"), managerA, confirmacion(e.pilotoA, e.pilotoA, "25", "18"))
            .andExpect(status().isBadRequest());
        // Posición repetida
        enviarJson(post(url + "/confirmar"), managerA,
            "{\"asignaciones\":[{\"carId\":9,\"pilotoId\":" + e.pilotoA + ",\"posicion\":1},"
                + "{\"carId\":4,\"pilotoId\":" + e.pilotoB + ",\"posicion\":1}]}")
            .andExpect(status().isBadRequest());
        // Puntos negativos
        enviarJson(post(url + "/confirmar"), managerA, confirmacion(e.pilotoA, e.pilotoB, "-1", "18"))
            .andExpect(status().isBadRequest());
        assertThat(sesiones.count()).isZero();
        assertThat(resultados.count()).isZero();
        assertThat(carreras.findById(e.carrera).orElseThrow().getEstado()).isEqualTo(Carrera.Estado.PROGRAMADA);

        // Rechazo: no genera resultados y no admite confirmación posterior
        enviar(post(url + "/rechazar"), managerA)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estado").value("RECHAZADA"));
        enviarJson(post(url + "/confirmar"), managerA, confirmacion(e.pilotoA, e.pilotoB, "25", "18"))
            .andExpect(status().isConflict());
        assertThat(importaciones.findById(importacion).orElseThrow().getEstado())
            .isEqualTo(ImportacionCarrera.Estado.RECHAZADA);
        assertThat(sesiones.count()).isZero();
    }

    @Test
    void noSeConfirmaSinParticipantesNiDosVeces() throws Exception {
        Escenario e = escenario();
        Long sinInscriptos = crearCarrera(managerA, e.liga, e.circuito, "Sin inscriptos");
        Long imp = cargarMuestra(e.liga, sinInscriptos, managerA);
        enviarJson(post(urlImportaciones(e.liga, sinInscriptos) + "/" + imp + "/confirmar"), managerA,
            confirmacion(e.pilotoA, e.pilotoB, "1", "1"))
            .andExpect(status().isBadRequest());

        Long importacion = cargarMuestra(e.liga, e.carrera, managerA);
        String url = urlImportaciones(e.liga, e.carrera) + "/" + importacion + "/confirmar";
        enviarJson(post(url), managerA, confirmacion(e.pilotoA, e.pilotoB, "25", "18")).andExpect(status().isOk());
        enviarJson(post(url), managerA, confirmacion(e.pilotoA, e.pilotoB, "25", "18")).andExpect(status().isConflict());
        // Con la carrera CARGADA no se modifican participantes ni se cargan más archivos
        enviarJson(put(urlCarrera(e.liga, e.carrera) + "/participantes"), managerA, "{\"pilotoIds\":[]}")
            .andExpect(status().isConflict());
        assertThat(resultados.count()).isEqualTo(2);
    }

    // ------------------------------------------------------------------ API pública

    @Test
    void apiPublicaEsDeSoloLecturaYServidoresSinDatosInventados() throws Exception {
        mvc.perform(post("/api/public/campeonatos").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/public/servidores"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].fuente").value("FIXTURE_DESARROLLO"))
            .andExpect(jsonPath("$[0].liveTimingUrl").value("https://example.org/live"))
            // Un enlace con esquema no http(s) nunca se entrega al navegador
            .andExpect(jsonPath("$[1].liveTimingUrl").doesNotExist());
    }

    // ------------------------------------------------------------------ utilidades

    private record Escenario(Long liga, Long circuito, Long carrera, Long pilotoA, Long pilotoB) { }

    /** Campeonato con dos pilotos inscriptos en una carrera, creado a través de la API. */
    private Escenario escenario() throws Exception {
        Long liga = crearLiga(managerA, "Liga A");
        Long circuito = id(enviarJson(post("/api/circuitos"), managerA,
            "{\"nombre\":\"Monza " + UUID.randomUUID() + "\",\"pais\":\"Italia\",\"longitudMetros\":5793}")
            .andExpect(status().isCreated()));
        Long equipo = crearEquipo(managerA, liga, "Equipo Azul");
        Long pilotoA = crearPiloto(managerA, liga, equipo, "Rapido");
        Long pilotoB = crearPiloto(managerA, liga, equipo, "Constante");
        Long carrera = crearCarrera(managerA, liga, circuito, "Fecha 1");
        enviarJson(put(urlCarrera(liga, carrera) + "/participantes"), managerA,
            "{\"pilotoIds\":[" + pilotoA + "," + pilotoB + "]}")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.participantes.length()").value(2));
        enviar(get("/api/ligas/" + liga + "/carreras"), managerA)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].estado").value("PROGRAMADA"));
        return new Escenario(liga, circuito, carrera, pilotoA, pilotoB);
    }

    private Long crearLiga(String token, String nombre) throws Exception {
        return id(enviarJson(post("/api/ligas"), token,
            "{\"nombre\":\"" + nombre + "\",\"temporada\":\"2026\"}").andExpect(status().isCreated()));
    }

    private Long crearEquipo(String token, Long liga, String nombre) throws Exception {
        return id(enviarJson(post("/api/ligas/" + liga + "/equipos"), token, "{\"nombre\":\"" + nombre + "\"}")
            .andExpect(status().isCreated()));
    }

    private Long crearPiloto(String token, Long liga, Long equipo, String nickname) throws Exception {
        return id(enviarJson(post("/api/ligas/" + liga + "/pilotos"), token,
            "{\"nombre\":\"Piloto " + nickname + "\",\"nickname\":\"" + nickname + "\",\"equipoId\":" + equipo + "}")
            .andExpect(status().isCreated()));
    }

    private Long crearCarrera(String token, Long liga, Long circuito, String nombre) throws Exception {
        return id(enviarJson(post("/api/ligas/" + liga + "/carreras"), token,
            "{\"nombre\":\"" + nombre + "\",\"circuitoId\":" + circuito + ",\"fechaHora\":\"2026-12-20T21:00:00\"}")
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.estado").value("PROGRAMADA")));
    }

    private Long cargarMuestra(Long liga, Long carrera, String token) throws Exception {
        byte[] datos = new ClassPathResource("ejemplos/ac-servidor-carrera.json").getContentAsByteArray();
        return id(mvc.perform(multipart(urlImportaciones(liga, carrera))
                .file(new MockMultipartFile("archivo", "resultado.json", MediaType.APPLICATION_JSON_VALUE, datos))
                .header(HttpHeaders.AUTHORIZATION, bearer(token)))
            .andExpect(status().isCreated()));
    }

    /** CarId 9 (primero en el archivo) y CarId 4 (segundo) de la muestra sintética. */
    private static String confirmacion(Long piloto9, Long piloto4, String puntos9, String puntos4) {
        return "{\"asignaciones\":[{\"carId\":9,\"pilotoId\":" + piloto9 + ",\"puntos\":" + puntos9 + "},"
            + "{\"carId\":4,\"pilotoId\":" + piloto4 + ",\"puntos\":" + puntos4 + "}]}";
    }

    private static MockMultipartFile muestra(String nombre, String contenido) {
        return new MockMultipartFile("archivo", nombre, MediaType.APPLICATION_JSON_VALUE,
            contenido.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private void crearUsuario(String email, Rol rol) {
        Usuario u = new Usuario(email, encoder.encode(PASSWORD), email);
        u.agregarRol(rol);
        usuarios.save(u);
    }

    private String login(String email) throws Exception {
        String respuesta = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    private ResultActions enviar(MockHttpServletRequestBuilder solicitud, String token) throws Exception {
        return mvc.perform(solicitud.header(HttpHeaders.AUTHORIZATION, bearer(token)));
    }

    private ResultActions enviarJson(MockHttpServletRequestBuilder solicitud, String token, String json)
            throws Exception {
        return mvc.perform(solicitud.header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static Long id(ResultActions acciones) throws Exception {
        Number id = JsonPath.read(acciones.andReturn().getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private static String urlCarrera(Long liga, Long carrera) {
        return "/api/ligas/" + liga + "/carreras/" + carrera;
    }

    private static String urlImportaciones(Long liga, Long carrera) {
        return urlCarrera(liga, carrera) + "/importaciones";
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }
}

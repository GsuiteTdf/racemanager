-- =============================================================================
-- RaceManager — DATOS DE DEMOSTRACIÓN (ficticios). Generado por generar_datos_demo.py
--
-- Campeonato, equipos, pilotos y resultados INVENTADOS para presentar el MVP cuando no hay
-- una carrera real en curso. El campeonato y los equipos llevan la marca "DEMO".
-- No hay datos personales, emails reales ni Steam GUID.
--
-- Los puntos de las fechas publicadas son los que "asignó" el organizador DEMO al confirmar
-- (escala 25-18-15-12-10-8-6-4-2-1 usada solo como ejemplo); RaceManager no impone reglamento.
--
-- Requiere un esquema completo (schema.sql o migraciones hasta 004). Ejecutar UNA sola vez:
-- el inicializador del backend lo omite si el campeonato DEMO ya existe.
-- El usuario organizador DEMO no puede iniciar sesión (hash inválido): la administración se
-- hace con el administrador creado por RACEMANAGER_ADMIN_EMAIL / RACEMANAGER_ADMIN_PASSWORD.
-- =============================================================================

USE racemanager;

-- Circuitos (catálogo; no se duplican si ya existen)
INSERT INTO circuito (nombre, pais, longitud_metros, cantidad_curvas) VALUES ('Monza', 'Italia', 5793, 11) ON DUPLICATE KEY UPDATE id = id;
INSERT INTO circuito (nombre, pais, longitud_metros, cantidad_curvas) VALUES ('Spa-Francorchamps', 'Bélgica', 7004, 19) ON DUPLICATE KEY UPDATE id = id;
INSERT INTO circuito (nombre, pais, longitud_metros, cantidad_curvas) VALUES ('Imola', 'Italia', 4909, 19) ON DUPLICATE KEY UPDATE id = id;
INSERT INTO circuito (nombre, pais, longitud_metros, cantidad_curvas) VALUES ('Nürburgring GP', 'Alemania', 5148, 15) ON DUPLICATE KEY UPDATE id = id;
INSERT INTO circuito (nombre, pais, longitud_metros, cantidad_curvas) VALUES ('Barcelona-Catalunya', 'España', 4657, 14) ON DUPLICATE KEY UPDATE id = id;
SET @circuito_0 = (SELECT id FROM circuito WHERE nombre = 'Monza');
SET @circuito_1 = (SELECT id FROM circuito WHERE nombre = 'Spa-Francorchamps');
SET @circuito_2 = (SELECT id FROM circuito WHERE nombre = 'Imola');
SET @circuito_3 = (SELECT id FROM circuito WHERE nombre = 'Nürburgring GP');
SET @circuito_4 = (SELECT id FROM circuito WHERE nombre = 'Barcelona-Catalunya');

-- Organizador DEMO (sin contraseña utilizable)
INSERT INTO usuario (email, password_hash, nombre, nickname, activo)
  VALUES ('organizador@demo.racemanager.invalid', '!sin-acceso-demo', 'Organizador DEMO', 'demo', 1);
SET @organizador = LAST_INSERT_ID();
INSERT INTO usuario_rol (usuario_id, rol_id) SELECT @organizador, id FROM rol WHERE codigo = 'MANAGER';

INSERT INTO liga (nombre, descripcion, temporada, manager_id)
  VALUES ('Campeonato DEMO RaceManager', 'Campeonato ficticio de demostración: pilotos, equipos y resultados inventados.', '2026 (DEMO)', @organizador);
SET @liga = LAST_INSERT_ID();

INSERT INTO equipo (liga_id, nombre) VALUES (@liga, 'Halcón Racing (DEMO)'); SET @equipo_0 = LAST_INSERT_ID();
INSERT INTO equipo (liga_id, nombre) VALUES (@liga, 'Cóndor Motorsport (DEMO)'); SET @equipo_1 = LAST_INSERT_ID();
INSERT INTO equipo (liga_id, nombre) VALUES (@liga, 'Pampa GT (DEMO)'); SET @equipo_2 = LAST_INSERT_ID();
INSERT INTO equipo (liga_id, nombre) VALUES (@liga, 'Andes Speed (DEMO)'); SET @equipo_3 = LAST_INSERT_ID();
INSERT INTO equipo (liga_id, nombre) VALUES (@liga, 'Delta Simsport (DEMO)'); SET @equipo_4 = LAST_INSERT_ID();
INSERT INTO piloto (equipo_id, nombre, nickname) VALUES (@equipo_0, 'Lucas Ferrero', 'LFerrero'); SET @piloto_0 = LAST_INSERT_ID();
INSERT INTO piloto (equipo_id, nombre, nickname) VALUES (@equipo_0, 'Martina Quiroga', 'MQuiroga'); SET @piloto_1 = LAST_INSERT_ID();
INSERT INTO piloto (equipo_id, nombre, nickname) VALUES (@equipo_1, 'Tomás Ibarra', 'TIbarra'); SET @piloto_2 = LAST_INSERT_ID();
INSERT INTO piloto (equipo_id, nombre, nickname) VALUES (@equipo_1, 'Valentina Sosa', 'VSosa'); SET @piloto_3 = LAST_INSERT_ID();
INSERT INTO piloto (equipo_id, nombre, nickname) VALUES (@equipo_2, 'Joaquín Medina', 'JMedina'); SET @piloto_4 = LAST_INSERT_ID();
INSERT INTO piloto (equipo_id, nombre, nickname) VALUES (@equipo_2, 'Camila Rivas', 'CRivas'); SET @piloto_5 = LAST_INSERT_ID();
INSERT INTO piloto (equipo_id, nombre, nickname) VALUES (@equipo_3, 'Nicolás Herrera', 'NHerrera'); SET @piloto_6 = LAST_INSERT_ID();
INSERT INTO piloto (equipo_id, nombre, nickname) VALUES (@equipo_3, 'Sofía Benítez', 'SBenitez'); SET @piloto_7 = LAST_INSERT_ID();
INSERT INTO piloto (equipo_id, nombre, nickname) VALUES (@equipo_4, 'Mateo Correa', 'MCorrea'); SET @piloto_8 = LAST_INSERT_ID();
INSERT INTO piloto (equipo_id, nombre, nickname) VALUES (@equipo_4, 'Julieta Paz', 'JPaz'); SET @piloto_9 = LAST_INSERT_ID();

-- Fecha 1 - Monza
INSERT INTO carrera (liga_id, circuito_id, nombre, fecha_hora) VALUES (@liga, @circuito_0, 'Fecha 1 - Monza', '2026-11-15 21:00:00');
SET @carrera_0 = LAST_INSERT_ID();
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_0, @piloto_0);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_0, @piloto_1);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_0, @piloto_2);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_0, @piloto_3);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_0, @piloto_4);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_0, @piloto_5);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_0, @piloto_6);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_0, @piloto_7);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_0, @piloto_8);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_0, @piloto_9);
INSERT INTO importacion_carrera (carrera_id, manager_id, nombre_archivo, hash_sha256, tamano_bytes, estado, procesado_en, revisado_por, revisado_en)
  VALUES (@carrera_0, @organizador, 'demo-fecha-1.json', '9ec4d78ee771903c701d2cee49840350bae4816ca9f29b2c8ffef20875dd6e18', 1, 'CONFIRMADA', '2026-11-15 21:00:00', @organizador, '2026-11-15 21:00:00');
INSERT INTO sesion (carrera_id, tipo, nombre, orden) VALUES (@carrera_0, 'CARRERA', 'Carrera', 1); SET @sesion_0 = LAST_INSERT_ID();
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_0, @piloto_0, 1, 20, 1970000, 98500, 25);
SET @resultado = LAST_INSERT_ID();
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 1, 99300, 33762, 32769, 32769, 1);
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 2, 98900, 33626, 32637, 32637, 1);
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 3, 98500, 33490, 32505, 32505, 1);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_0, @piloto_2, 2, 20, 1973184, 98719, 18);
SET @resultado = LAST_INSERT_ID();
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 1, 99519, 33836, 32841, 32842, 1);
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 2, 99119, 33700, 32709, 32710, 1);
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 3, 98719, 33564, 32577, 32578, 1);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_0, @piloto_1, 3, 20, 1976317, 98815, 15);
SET @resultado = LAST_INSERT_ID();
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 1, 99615, 33869, 32872, 32874, 1);
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 2, 99215, 33733, 32740, 32742, 1);
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 3, 98815, 33597, 32608, 32610, 1);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_0, @piloto_4, 4, 20, 1979518, 98985, 12);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_0, @piloto_3, 5, 20, 1982651, 99081, 10);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_0, @piloto_6, 6, 20, 1985852, 99251, 8);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_0, @piloto_5, 7, 20, 1988985, 99347, 6);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_0, @piloto_8, 8, 20, 1992186, 99517, 4);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_0, @piloto_7, 9, 20, 1995319, 99613, 2);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_0, @piloto_9, 10, 20, 1998503, 99742, 1);
UPDATE carrera SET estado = 'PUBLICADA', publicada_en = '2026-11-15 21:00:00', publicada_por = @organizador WHERE id = @carrera_0;

-- Fecha 2 - Spa
INSERT INTO carrera (liga_id, circuito_id, nombre, fecha_hora) VALUES (@liga, @circuito_1, 'Fecha 2 - Spa', '2026-11-29 21:00:00');
SET @carrera_1 = LAST_INSERT_ID();
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_1, @piloto_0);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_1, @piloto_1);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_1, @piloto_2);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_1, @piloto_3);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_1, @piloto_4);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_1, @piloto_5);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_1, @piloto_6);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_1, @piloto_7);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_1, @piloto_8);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_1, @piloto_9);
INSERT INTO importacion_carrera (carrera_id, manager_id, nombre_archivo, hash_sha256, tamano_bytes, estado, procesado_en, revisado_por, revisado_en)
  VALUES (@carrera_1, @organizador, 'demo-fecha-2.json', '1106aa3b023816c5af38708c58b5a3b3c93a9f16772e7c2a60fe029ec55d554b', 1, 'CONFIRMADA', '2026-11-29 21:00:00', @organizador, '2026-11-29 21:00:00');
INSERT INTO sesion (carrera_id, tipo, nombre, orden) VALUES (@carrera_1, 'CARRERA', 'Carrera', 1); SET @sesion_1 = LAST_INSERT_ID();
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_1, @piloto_0, 1, 20, 2736000, 136800, 25);
SET @resultado = LAST_INSERT_ID();
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 1, 137600, 46784, 45408, 45408, 1);
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 2, 137200, 46648, 45276, 45276, 1);
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 3, 136800, 46512, 45144, 45144, 1);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_1, @piloto_4, 2, 20, 2739218, 137011, 18);
SET @resultado = LAST_INSERT_ID();
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 1, 137811, 46855, 45477, 45479, 1);
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 2, 137411, 46719, 45345, 45347, 1);
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 3, 137011, 46583, 45213, 45215, 1);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_1, @piloto_2, 3, 20, 2742334, 137156, 15);
SET @resultado = LAST_INSERT_ID();
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 1, 137956, 46905, 45525, 45526, 1);
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 2, 137556, 46769, 45393, 45394, 1);
INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) VALUES (@resultado, 3, 137156, 46633, 45261, 45262, 1);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_1, @piloto_1, 4, 20, 2745467, 137252, 12);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_1, @piloto_6, 5, 20, 2748702, 137414, 10);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_1, @piloto_3, 6, 20, 2751801, 137518, 8);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_1, @piloto_5, 7, 20, 2754985, 137647, 6);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_1, @piloto_7, 8, 20, 2758169, 137776, 4);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_1, @piloto_9, 9, 20, 2761353, 137905, 2);
INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) VALUES (@sesion_1, @piloto_8, 10, 20, 2764486, 138091, 1);
UPDATE carrera SET estado = 'PUBLICADA', publicada_en = '2026-11-29 21:00:00', publicada_por = @organizador WHERE id = @carrera_1;

-- Fecha 3 - Imola
INSERT INTO carrera (liga_id, circuito_id, nombre, fecha_hora) VALUES (@liga, @circuito_2, 'Fecha 3 - Imola', '2026-12-13 21:00:00');
SET @carrera_2 = LAST_INSERT_ID();
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_2, @piloto_0);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_2, @piloto_1);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_2, @piloto_2);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_2, @piloto_3);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_2, @piloto_4);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_2, @piloto_5);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_2, @piloto_6);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_2, @piloto_7);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_2, @piloto_8);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_2, @piloto_9);

-- Fecha 4 - Nürburgring
INSERT INTO carrera (liga_id, circuito_id, nombre, fecha_hora) VALUES (@liga, @circuito_3, 'Fecha 4 - Nürburgring', '2027-01-10 21:00:00');
SET @carrera_3 = LAST_INSERT_ID();
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_3, @piloto_0);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_3, @piloto_1);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_3, @piloto_2);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_3, @piloto_3);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_3, @piloto_4);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_3, @piloto_5);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_3, @piloto_6);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_3, @piloto_7);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_3, @piloto_8);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_3, @piloto_9);

-- Fecha 5 - Barcelona
INSERT INTO carrera (liga_id, circuito_id, nombre, fecha_hora) VALUES (@liga, @circuito_4, 'Fecha 5 - Barcelona', '2027-01-24 21:00:00');
SET @carrera_4 = LAST_INSERT_ID();
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_4, @piloto_0);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_4, @piloto_1);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_4, @piloto_2);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_4, @piloto_3);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_4, @piloto_4);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_4, @piloto_5);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_4, @piloto_6);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_4, @piloto_7);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_4, @piloto_8);
INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_4, @piloto_9);


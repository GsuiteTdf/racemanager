"""Genera database/demo/datos-demo.sql (datos FICTICIOS de demostración).

Uso: python3 database/demo/generar_datos_demo.py
El SQL resultante se versiona; este script solo documenta cómo se construyó.
"""
import hashlib
from pathlib import Path

PILOTOS = [("Lucas Ferrero", "LFerrero", "Halcón Racing"), ("Martina Quiroga", "MQuiroga", "Halcón Racing"),
           ("Tomás Ibarra", "TIbarra", "Cóndor Motorsport"), ("Valentina Sosa", "VSosa", "Cóndor Motorsport"),
           ("Joaquín Medina", "JMedina", "Pampa GT"), ("Camila Rivas", "CRivas", "Pampa GT"),
           ("Nicolás Herrera", "NHerrera", "Andes Speed"), ("Sofía Benítez", "SBenitez", "Andes Speed"),
           ("Mateo Correa", "MCorrea", "Delta Simsport"), ("Julieta Paz", "JPaz", "Delta Simsport")]
CIRCUITOS = [("Monza", "Italia", 5793, 11), ("Spa-Francorchamps", "Bélgica", 7004, 19),
             ("Imola", "Italia", 4909, 19), ("Nürburgring GP", "Alemania", 5148, 15),
             ("Barcelona-Catalunya", "España", 4657, 14)]
FECHAS = [("Fecha 1 - Monza", 0, "2026-11-15 21:00:00", True), ("Fecha 2 - Spa", 1, "2026-11-29 21:00:00", True),
          ("Fecha 3 - Imola", 2, "2026-12-13 21:00:00", False), ("Fecha 4 - Nürburgring", 3, "2027-01-10 21:00:00", False),
          ("Fecha 5 - Barcelona", 4, "2027-01-24 21:00:00", False)]
PUNTOS_EJEMPLO = [25, 18, 15, 12, 10, 8, 6, 4, 2, 1]
ORDEN_LLEGADA = {0: [0, 2, 1, 4, 3, 6, 5, 8, 7, 9], 1: [0, 4, 2, 1, 6, 3, 5, 7, 9, 8]}
VUELTA_BASE_MS = {0: 98500, 1: 136800}

ENCABEZADO = """-- =============================================================================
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
"""


def generar() -> str:
    equipos = list(dict.fromkeys(e for _, _, e in PILOTOS))
    sql = [ENCABEZADO, "-- Circuitos (catálogo; no se duplican si ya existen)"]
    for nombre, pais, longitud, curvas in CIRCUITOS:
        sql.append(f"INSERT INTO circuito (nombre, pais, longitud_metros, cantidad_curvas) "
                   f"VALUES ('{nombre}', '{pais}', {longitud}, {curvas}) ON DUPLICATE KEY UPDATE id = id;")
    for i, (nombre, *_) in enumerate(CIRCUITOS):
        sql.append(f"SET @circuito_{i} = (SELECT id FROM circuito WHERE nombre = '{nombre}');")
    sql.append("""
-- Organizador DEMO (sin contraseña utilizable)
INSERT INTO usuario (email, password_hash, nombre, nickname, activo)
  VALUES ('organizador@demo.racemanager.invalid', '!sin-acceso-demo', 'Organizador DEMO', 'demo', 1);
SET @organizador = LAST_INSERT_ID();
INSERT INTO usuario_rol (usuario_id, rol_id) SELECT @organizador, id FROM rol WHERE codigo = 'MANAGER';

INSERT INTO liga (nombre, descripcion, temporada, manager_id)
  VALUES ('Campeonato DEMO RaceManager', 'Campeonato ficticio de demostración: pilotos, equipos y resultados inventados.', '2026 (DEMO)', @organizador);
SET @liga = LAST_INSERT_ID();
""")
    for i, equipo in enumerate(equipos):
        sql.append(f"INSERT INTO equipo (liga_id, nombre) VALUES (@liga, '{equipo} (DEMO)'); SET @equipo_{i} = LAST_INSERT_ID();")
    for i, (nombre, nick, equipo) in enumerate(PILOTOS):
        sql.append(f"INSERT INTO piloto (equipo_id, nombre, nickname) VALUES (@equipo_{equipos.index(equipo)}, "
                   f"'{nombre}', '{nick}'); SET @piloto_{i} = LAST_INSERT_ID();")
    sql.append("")
    for f, (nombre, circuito, fecha, publicada) in enumerate(FECHAS):
        sql.append(f"-- {nombre}")
        sql.append(f"INSERT INTO carrera (liga_id, circuito_id, nombre, fecha_hora) VALUES (@liga, @circuito_{circuito}, '{nombre}', '{fecha}');")
        sql.append(f"SET @carrera_{f} = LAST_INSERT_ID();")
        for i in range(len(PILOTOS)):
            sql.append(f"INSERT INTO carrera_piloto (carrera_id, piloto_id) VALUES (@carrera_{f}, @piloto_{i});")
        if publicada:
            huella = hashlib.sha256(f"racemanager-demo-fecha-{f + 1}".encode()).hexdigest()
            sql.append("INSERT INTO importacion_carrera (carrera_id, manager_id, nombre_archivo, hash_sha256, tamano_bytes, estado, procesado_en, revisado_por, revisado_en)")
            sql.append(f"  VALUES (@carrera_{f}, @organizador, 'demo-fecha-{f + 1}.json', '{huella}', 1, 'CONFIRMADA', '{fecha}', @organizador, '{fecha}');")
            sql.append(f"INSERT INTO sesion (carrera_id, tipo, nombre, orden) VALUES (@carrera_{f}, 'CARRERA', 'Carrera', 1); SET @sesion_{f} = LAST_INSERT_ID();")
            for pos, i in enumerate(ORDEN_LLEGADA[f]):
                mejor = VUELTA_BASE_MS[f] + pos * 137 + (i * 41) % 90
                total = 20 * VUELTA_BASE_MS[f] + pos * 3150 + i * 17
                sql.append(f"INSERT INTO resultado_sesion (sesion_id, piloto_id, posicion, vueltas_completadas, tiempo_total_ms, mejor_vuelta_ms, puntos) "
                           f"VALUES (@sesion_{f}, @piloto_{i}, {pos + 1}, 20, {total}, {mejor}, {PUNTOS_EJEMPLO[pos]});")
                if pos < 3:
                    sql.append("SET @resultado = LAST_INSERT_ID();")
                    for v in range(1, 4):
                        t = mejor + (3 - v) * 400
                        s1, s2 = int(t * 0.34), int(t * 0.33)
                        sql.append(f"INSERT INTO vuelta (resultado_sesion_id, numero_vuelta, tiempo_total_ms, sector1_ms, sector2_ms, sector3_ms, valida) "
                                   f"VALUES (@resultado, {v}, {t}, {s1}, {s2}, {t - s1 - s2}, 1);")
            sql.append(f"UPDATE carrera SET estado = 'PUBLICADA', publicada_en = '{fecha}', publicada_por = @organizador WHERE id = @carrera_{f};")
        sql.append("")
    return "\n".join(sql) + "\n"


if __name__ == "__main__":
    destino = Path(__file__).with_name("datos-demo.sql")
    destino.write_text(generar(), encoding="utf-8")
    print(f"Generado {destino}")

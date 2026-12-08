-- =============================================================================
-- RaceManager — Migración 004: puntos oficiales por resultado (MVP campeonato público)
-- Aplicar DESPUÉS de 002 y 003, solo sobre bases creadas con una versión anterior.
-- Una base nueva creada con database/schema.sql ya incluye este cambio.
--
-- No existe todavía un reglamento de puntos aprobado: el organizador asigna los puntos
-- oficiales de cada resultado al confirmar la importación y la tabla general los suma
-- (solo de carreras PUBLICADA). Así no se fija en el código un sistema tipo F1.
-- =============================================================================

USE racemanager;

ALTER TABLE resultado_sesion
  ADD COLUMN puntos DECIMAL(6,2) NULL AFTER mejor_vuelta_ms,
  ADD CONSTRAINT ck_resultado_puntos CHECK (puntos IS NULL OR puntos >= 0);

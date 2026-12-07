-- =====================================================================================
--  GeoTracker - Links para compartir un entrenamiento o una comparación (esquema "deporte")
--  Versión 1 - 2026-12-07 - PostgreSQL
--
--  QUÉ HACE
--    Crea la tabla deporte.compartido. Cada fila es un link público de solo lectura:
--    un código al azar (token) que apunta a un entrenamiento, o a dos si es una comparación.
--    El link no lleva el recorrido_id ni el usuario_id: quien lo recibe no puede usarlos
--    para borrar ni para listar otros entrenamientos.
--
--  QUÉ NO HACE (regla fundamental)
--    * NO modifica, altera ni borra NINGUNA tabla, columna, índice o constraint existente.
--    * Las FOREIGN KEY apuntan solo a deporte.entrenamiento (mismo esquema): si se borra el
--      entrenamiento, se borran sus links.
--
--  Se puede ejecutar más de una vez: todo usa IF NOT EXISTS.
-- =====================================================================================

BEGIN;

CREATE TABLE IF NOT EXISTS deporte.compartido (
    token        varchar(40)  PRIMARY KEY,                -- 128 bits al azar, base64url
    tipo         varchar(16)  NOT NULL CHECK (tipo IN ('ENTRENAMIENTO', 'COMPARACION')),
    recorrido_a  uuid         NOT NULL REFERENCES deporte.entrenamiento (recorrido_id) ON DELETE CASCADE,
    recorrido_b  uuid                  REFERENCES deporte.entrenamiento (recorrido_id) ON DELETE CASCADE,
    usuario_id   varchar      NOT NULL,                   -- quien compartió (= public.usuario.id)
    creado       timestamp    NOT NULL DEFAULT (now() AT TIME ZONE 'America/Montevideo'),
    vence        timestamp    NOT NULL,
    anulado      boolean      NOT NULL DEFAULT false,
    CHECK ((tipo = 'ENTRENAMIENTO' AND recorrido_b IS NULL)
        OR (tipo = 'COMPARACION' AND recorrido_b IS NOT NULL AND recorrido_b <> recorrido_a)),
    CHECK (vence > creado)
);

COMMENT ON TABLE deporte.compartido IS
    'Links públicos de solo lectura (portal: compartido.html?t=token). Vencen en "vence" (hora de Montevideo) o al anularlos.';

-- v1 tenía varchar(12) y 'ENTRENAMIENTO' tiene 13 letras: si la tabla ya existía, se agranda.
ALTER TABLE deporte.compartido ALTER COLUMN tipo TYPE varchar(16);

CREATE INDEX IF NOT EXISTS compartido_recorrido_a_idx ON deporte.compartido (recorrido_a);
CREATE INDEX IF NOT EXISTS compartido_recorrido_b_idx ON deporte.compartido (recorrido_b);

COMMIT;

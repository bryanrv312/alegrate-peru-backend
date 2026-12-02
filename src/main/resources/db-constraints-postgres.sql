-- Script opcional para PostgreSQL (ejecutar después de que Hibernate cree las tablas con ddl-auto=update).
-- Contiene restricciones avanzadas de PostgreSQL que JPA no genera automáticamente.

-- 1. Garantizar como máximo una sola causa con estado 'ACTIVA' simultáneamente
CREATE UNIQUE INDEX IF NOT EXISTS uq_causa_unica_activa
    ON causas (estado)
    WHERE estado = 'ACTIVA';

-- 2. Constraints CHECK para integridad financiera y reglas de dominio
DO $$
BEGIN
    -- Causas
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_causas_meta_soles_pos') THEN
        ALTER TABLE causas ADD CONSTRAINT chk_causas_meta_soles_pos CHECK (meta_soles > 0);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_causas_recaudado_inicial_no_neg') THEN
        ALTER TABLE causas ADD CONSTRAINT chk_causas_recaudado_inicial_no_neg CHECK (recaudado_inicial_pen >= 0);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_causas_rango_fechas') THEN
        ALTER TABLE causas ADD CONSTRAINT chk_causas_rango_fechas CHECK (finaliza_en >= inicia_en);
    END IF;

    -- Historias sociales
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_historias_orden_pos') THEN
        ALTER TABLE historias_sociales ADD CONSTRAINT chk_historias_orden_pos CHECK (orden >= 1);
    END IF;

    -- Donaciones
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_donaciones_monto_bruto_pos') THEN
        ALTER TABLE donaciones ADD CONSTRAINT chk_donaciones_monto_bruto_pos CHECK (monto_bruto > 0);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_donaciones_tipo_cambio_pos') THEN
        ALTER TABLE donaciones ADD CONSTRAINT chk_donaciones_tipo_cambio_pos CHECK (tipo_cambio > 0);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_donaciones_monto_pen_pos') THEN
        ALTER TABLE donaciones ADD CONSTRAINT chk_donaciones_monto_pen_pos CHECK (monto_equivalente_pen > 0);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_donaciones_telefono_9_digitos') THEN
        ALTER TABLE donaciones ADD CONSTRAINT chk_donaciones_telefono_9_digitos
            CHECK (telefono_donante IS NULL OR telefono_donante ~ '^[0-9]{9}$');
    END IF;

    -- Reclamaciones
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_reclamaciones_monto_no_neg') THEN
        ALTER TABLE reclamaciones ADD CONSTRAINT chk_reclamaciones_monto_no_neg
            CHECK (monto_reclamado_pen IS NULL OR monto_reclamado_pen >= 0);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_reclamaciones_acepta_privacidad') THEN
        ALTER TABLE reclamaciones ADD CONSTRAINT chk_reclamaciones_acepta_privacidad
            CHECK (acepta_privacidad = TRUE);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_reclamaciones_apoderado_menor') THEN
        ALTER TABLE reclamaciones ADD CONSTRAINT chk_reclamaciones_apoderado_menor
            CHECK (es_mayor_edad = TRUE OR (nombre_apoderado IS NOT NULL AND length(trim(nombre_apoderado)) > 0));
    END IF;
END $$;
